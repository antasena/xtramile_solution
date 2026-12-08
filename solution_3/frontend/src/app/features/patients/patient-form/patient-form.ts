import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Gender, PatientRequest } from '../../../core/models/patient.model';
import { State } from '../../../core/models/state.model';
import { PatientApiService } from '../../../core/services/patient-api.service';
import { StateApiService } from '../../../core/services/state-api.service';

function pastDateValidator(control: AbstractControl<string>): ValidationErrors | null {
  if (!control.value) {
    return null;
  }

  const value = new Date(`${control.value}T00:00:00`);
  if (Number.isNaN(value.getTime())) {
    return { dateFormat: true };
  }

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return value < today ? null : { pastDate: true };
}

function nonBlankValidator(control: AbstractControl<string>): ValidationErrors | null {
  return typeof control.value === 'string' && control.value.trim().length === 0
    ? { required: true }
    : null;
}

function backendMessage(error: HttpErrorResponse, fallback: string): string {
  const message = (error.error as { message?: unknown } | null)?.message;
  return typeof message === 'string' && message.trim() ? message : fallback;
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-patient-form',
  styleUrl: './patient-form.scss',
  templateUrl: './patient-form.html',
})
export class PatientForm {
  private readonly formBuilder = inject(FormBuilder);
  private readonly patientApi = inject(PatientApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly stateApi = inject(StateApiService);

  private readonly pid = this.route.snapshot.paramMap.get('pid');
  private readonly version = signal(0);

  protected readonly isEditMode = this.pid !== null;
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly errorMessage = signal('');
  protected readonly patientLoadFailed = signal(false);
  protected readonly states = signal<State[]>([]);
  protected readonly statesErrorMessage = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    firstName: ['', [Validators.required, nonBlankValidator, Validators.maxLength(100)]],
    lastName: ['', [Validators.required, nonBlankValidator, Validators.maxLength(100)]],
    dateOfBirth: ['', [Validators.required, pastDateValidator]],
    gender: ['', Validators.required],
    phoneNumber: [
      '',
      [
        Validators.required,
        Validators.maxLength(32),
        Validators.pattern(/^(?:\+61|0)[23478]\d{8}$/),
      ],
    ],
    address: this.formBuilder.nonNullable.group({
      addressLine: ['', [Validators.required, nonBlankValidator, Validators.maxLength(255)]],
      suburb: ['', [Validators.required, nonBlankValidator, Validators.maxLength(100)]],
      state: ['', Validators.required],
      postcode: ['', [Validators.required, Validators.pattern(/^\d{4}$/)]],
    }),
  });

  constructor() {
    this.stateApi.list().subscribe({
      next: (states) => this.states.set(states),
      error: () => this.statesErrorMessage.set('Unable to load states. Please refresh the page.'),
    });

    if (!this.pid) {
      this.loading.set(false);
      return;
    }

    this.loadPatient(this.pid);
  }

  protected retryLoadPatient(): void {
    if (!this.pid || this.loading()) {
      return;
    }

    this.errorMessage.set('');
    this.loadPatient(this.pid);
  }

  private loadPatient(pid: string): void {
    this.loading.set(true);
    this.patientLoadFailed.set(false);

    this.patientApi
      .findByPid(pid)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (patient) => {
          this.version.set(patient.version);
          this.form.patchValue({
            firstName: patient.firstName,
            lastName: patient.lastName,
            dateOfBirth: patient.dateOfBirth,
            gender: patient.gender,
            phoneNumber: patient.phoneNumber,
            address: patient.address,
          });
        },
        error: (error: HttpErrorResponse) => {
          this.patientLoadFailed.set(true);
          this.errorMessage.set(backendMessage(error, 'Unable to load the patient.'));
        },
      });
  }

  protected submit(): void {
    if (this.saving() || this.loading()) {
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.errorMessage.set('');
    this.saving.set(true);

    const value = this.form.getRawValue();
    const request: PatientRequest = {
      firstName: value.firstName.trim(),
      lastName: value.lastName.trim(),
      dateOfBirth: value.dateOfBirth,
      gender: value.gender as Gender,
      phoneNumber: value.phoneNumber.trim(),
      address: {
        addressLine: value.address.addressLine.trim(),
        suburb: value.address.suburb.trim(),
        state: value.address.state,
        postcode: value.address.postcode.trim(),
      },
    };

    const operation = this.pid
      ? this.patientApi.update(this.pid, { ...request, version: this.version() })
      : this.patientApi.create(request);

    operation.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        sessionStorage.setItem(
          'patient.flashMessage',
          this.isEditMode ? 'Patient updated successfully.' : 'Patient created successfully.',
        );
        void this.router.navigateByUrl('/patients');
      },
      error: (error: HttpErrorResponse) => {
        this.errorMessage.set(
          backendMessage(error, 'Unable to save the patient. Please try again.'),
        );
      },
    });
  }
}
