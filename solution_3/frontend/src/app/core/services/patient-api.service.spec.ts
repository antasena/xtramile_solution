import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { PageResponse } from '../models/page.model';
import { Patient, PatientRequest } from '../models/patient.model';
import { PatientApiService } from './patient-api.service';

describe('PatientApiService', () => {
  let service: PatientApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(PatientApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('searches patients with server-side pagination parameters', () => {
    const page: PageResponse<Patient> = {
      content: [],
      page: 1,
      size: 20,
      totalElements: 0,
      totalPages: 0,
      first: false,
      last: true,
      sort: ['firstName,desc'],
    };
    let actual: PageResponse<Patient> | undefined;

    service
      .search({ search: ' Smith ', page: 1, size: 20, sort: 'firstName,desc' })
      .subscribe((result) => {
        actual = result;
      });

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('search')).toBe('Smith');
    expect(request.request.params.get('page')).toBe('1');
    expect(request.request.params.get('size')).toBe('20');
    expect(request.request.params.get('sort')).toBe('firstName,desc');
    request.flush(page);

    expect(actual).toEqual(page);
  });

  it('uses default pagination parameters for blank searches', () => {
    service.search().subscribe();

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('page')).toBe('0');
    expect(request.request.params.get('size')).toBe('10');
    expect(request.request.params.get('sort')).toBe('lastName,asc');
    expect(request.request.params.has('search')).toBe(false);
    request.flush({});
  });

  it('maps patient CRUD requests', () => {
    const body: PatientRequest = {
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

    service.findByPid('P000001').subscribe();
    const findRequest = httpMock.expectOne('/api/patients/P000001');
    expect(findRequest.request.method).toBe('GET');
    findRequest.flush({});

    service.create(body).subscribe();
    const createRequest = httpMock.expectOne('/api/patients');
    expect(createRequest.request.method).toBe('POST');
    expect(createRequest.request.body).toEqual(body);
    createRequest.flush({});

    service.update('P000001', { ...body, version: 0 }).subscribe();
    const updateRequest = httpMock.expectOne('/api/patients/P000001');
    expect(updateRequest.request.method).toBe('PUT');
    expect(updateRequest.request.body).toEqual({ ...body, version: 0 });
    updateRequest.flush({});

    service.delete('P000001').subscribe();
    const deleteRequest = httpMock.expectOne('/api/patients/P000001');
    expect(deleteRequest.request.method).toBe('DELETE');
    deleteRequest.flush(null);
  });
});
