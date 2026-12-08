import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter, Router } from '@angular/router';
import { Patient } from '../../../core/models/patient.model';
import { PatientForm } from './patient-form';

@Component({ template: '' })
class PatientsDestination {}

const states = [{ code: 'NSW', name: 'New South Wales' }];

const patient: Patient = {
  pid: 'P000001',
  firstName: 'John',
  lastName: 'Doe',
  dateOfBirth: '1985-04-12',
  gender: 'MALE',
  phoneNumber: '0412345678',
  version: 3,
  address: {
    addressLine: '1 Example Street',
    suburb: 'Sydney',
    state: 'NSW',
    postcode: '2000',
  },
  createdAt: '2026-01-01T00:00:00Z',
  updatedAt: '2026-01-01T00:00:00Z',
};

function validFormValue() {
  return {
    firstName: 'Jane',
    lastName: 'Smith',
    dateOfBirth: '1985-04-12',
    gender: 'FEMALE',
    phoneNumber: '0412345678',
    address: {
      addressLine: '12 Example Street',
      suburb: 'Sydney',
      state: 'NSW',
      postcode: '2000',
    },
  };
}

describe('PatientForm', () => {
  let httpMock: HttpTestingController;

  async function configure(editMode = false) {
    await TestBed.configureTestingModule({
      imports: [PatientForm],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: 'patients', component: PatientsDestination }]),
        ...(editMode
          ? [
              {
                provide: ActivatedRoute,
                useValue: { snapshot: { paramMap: { get: () => 'P000001' } } },
              },
            ]
          : []),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  }

  beforeEach(() => {
    sessionStorage.clear();
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    sessionStorage.clear();
    localStorage.clear();
    TestBed.resetTestingModule();
  });

  it('creates a patient and returns to the grid', async () => {
    await configure();
    const fixture = TestBed.createComponent(PatientForm);
    fixture.detectChanges();
    httpMock.expectOne('/api/states').flush(states);

    (fixture.componentInstance as any).form.patchValue(validFormValue());
    fixture.detectChanges();
    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('button[type="submit"]')!
      .click();

    const request = httpMock.expectOne('/api/patients');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(validFormValue());
    request.flush(patient);
    await fixture.whenStable();

    expect(TestBed.inject(Router).url).toBe('/patients');
    expect(sessionStorage.getItem('patient.flashMessage')).toBe('Patient created successfully.');
  });

  it('validates required fields before submitting', async () => {
    await configure();
    const fixture = TestBed.createComponent(PatientForm);
    fixture.detectChanges();
    httpMock.expectOne('/api/states').flush(states);

    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('button[type="submit"]')!
      .click();
    fixture.detectChanges();

    httpMock.expectNone('/api/patients');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('First name is required.');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Postcode is required.');
  });

  it('loads an existing patient and submits the versioned update', async () => {
    await configure(true);
    const fixture = TestBed.createComponent(PatientForm);
    fixture.detectChanges();

    httpMock.expectOne('/api/states').flush(states);
    httpMock.expectOne('/api/patients/P000001').flush(patient);
    fixture.detectChanges();

    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('button[type="submit"]')!
      .click();

    const request = httpMock.expectOne('/api/patients/P000001');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({
      firstName: patient.firstName,
      lastName: patient.lastName,
      dateOfBirth: patient.dateOfBirth,
      gender: patient.gender,
      phoneNumber: patient.phoneNumber,
      address: patient.address,
      version: 3,
    });
    request.flush(patient);
    await fixture.whenStable();

    expect(TestBed.inject(Router).url).toBe('/patients');
    expect(sessionStorage.getItem('patient.flashMessage')).toBe('Patient updated successfully.');
  });

  it('displays backend validation errors', async () => {
    await configure();
    const fixture = TestBed.createComponent(PatientForm);
    fixture.detectChanges();
    httpMock.expectOne('/api/states').flush(states);

    (fixture.componentInstance as any).form.patchValue(validFormValue());
    fixture.detectChanges();
    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('button[type="submit"]')!
      .click();

    httpMock
      .expectOne('/api/patients')
      .flush(
        {
          message:
            'Active patient already exists with the same first name, last name, and date of birth',
        },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Active patient already exists with the same first name, last name, and date of birth',
    );
  });
});
