import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { debounceTime, distinctUntilChanged, finalize } from 'rxjs';
import { Patient } from '../../../core/models/patient.model';
import { AuthApiService } from '../../../core/services/auth-api.service';
import { PatientApiService } from '../../../core/services/patient-api.service';

function backendMessage(error: HttpErrorResponse, fallback: string): string {
  const message = (error.error as { message?: unknown } | null)?.message;
  return typeof message === 'string' && message.trim() ? message : fallback;
}

@Component({
  imports: [DatePipe, ReactiveFormsModule, RouterLink],
  selector: 'app-patient-grid',
  styleUrl: './patient-grid.scss',
  templateUrl: './patient-grid.html',
})
export class PatientGrid {
  private readonly authApi = inject(AuthApiService);
  private readonly patientApi = inject(PatientApiService);
  private readonly router = inject(Router);

  protected readonly searchControl = new FormControl('', { nonNullable: true });
  protected readonly patients = signal<Patient[]>([]);
  protected readonly loading = signal(true);
  protected readonly errorMessage = signal('');
  protected readonly successMessage = signal('');
  protected readonly deleteErrorMessage = signal('');
  protected readonly patientPendingDeletion = signal<Patient | null>(null);
  protected readonly deleting = signal(false);
  protected readonly page = signal(0);
  protected readonly pageSize = signal(10);
  protected readonly totalElements = signal(0);
  protected readonly totalPages = signal(0);

  protected readonly visiblePages = computed(() => {
    const total = this.totalPages();
    const current = this.page();

    if (total <= 5) {
      return Array.from({ length: total }, (_, index) => index);
    }

    const start = Math.max(0, Math.min(current - 2, total - 5));
    return Array.from({ length: 5 }, (_, index) => start + index);
  });

  constructor() {
    const flashMessage = sessionStorage.getItem('patient.flashMessage');
    if (flashMessage) {
      this.successMessage.set(flashMessage);
      sessionStorage.removeItem('patient.flashMessage');
    }

    this.searchControl.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed())
      .subscribe(() => this.search());

    this.loadPatients();
  }

  protected search(): void {
    this.page.set(0);
    this.loadPatients();
  }

  protected goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.page()) {
      return;
    }

    this.page.set(page);
    this.loadPatients();
  }

  protected previousPage(): void {
    this.goToPage(this.page() - 1);
  }

  protected nextPage(): void {
    this.goToPage(this.page() + 1);
  }

  protected requestDelete(patient: Patient): void {
    this.deleteErrorMessage.set('');
    this.patientPendingDeletion.set(patient);
  }

  protected cancelDelete(): void {
    if (!this.deleting()) {
      this.patientPendingDeletion.set(null);
    }
  }

  protected confirmDelete(): void {
    const patient = this.patientPendingDeletion();
    if (!patient || this.deleting()) {
      return;
    }

    this.deleting.set(true);
    this.deleteErrorMessage.set('');

    this.patientApi
      .delete(patient.pid)
      .pipe(finalize(() => this.deleting.set(false)))
      .subscribe({
        next: () => {
          this.patientPendingDeletion.set(null);
          this.successMessage.set(`Patient ${patient.pid} deleted successfully.`);
          this.errorMessage.set('');

          if (this.patients().length === 1 && this.page() > 0) {
            this.page.update((current) => current - 1);
          }
          this.loadPatients();
        },
        error: (error: HttpErrorResponse) => {
          if (error.status === 401) {
            this.authApi.logout();
            void this.router.navigateByUrl('/login');
            return;
          }

          this.deleteErrorMessage.set(backendMessage(error, 'Unable to delete the patient.'));
        },
      });
  }

  protected logout(): void {
    this.authApi.logout();
    void this.router.navigateByUrl('/login');
  }

  private loadPatients(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.patientApi
      .search({
        search: this.searchControl.value,
        page: this.page(),
        size: this.pageSize(),
      })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (response) => {
          this.patients.set(response.content);
          this.page.set(response.page);
          this.pageSize.set(response.size);
          this.totalElements.set(response.totalElements);
          this.totalPages.set(response.totalPages);
        },
        error: (error: HttpErrorResponse) => {
          this.patients.set([]);

          if (error.status === 401) {
            this.authApi.logout();
            void this.router.navigateByUrl('/login');
            return;
          }

          this.errorMessage.set('Unable to load patients. Please try again.');
        },
      });
  }
}
