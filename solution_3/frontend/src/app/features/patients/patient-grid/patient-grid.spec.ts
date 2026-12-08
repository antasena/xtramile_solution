import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PageResponse } from '../../../core/models/page.model';
import { Patient } from '../../../core/models/patient.model';
import { PatientGrid } from './patient-grid';

const patient: Patient = {
  pid: 'P000001',
  firstName: 'John',
  lastName: 'Doe',
  dateOfBirth: '1985-04-12',
  gender: 'MALE',
  phoneNumber: '+61412345000',
  version: 0,
  address: {
    addressLine: '1 Example Street',
    suburb: 'Sydney',
    state: 'NSW',
    postcode: '2000',
  },
  createdAt: '2026-01-01T00:00:00Z',
  updatedAt: '2026-01-01T00:00:00Z',
};

function pageResponse(
  content: Patient[],
  page = 0,
  totalElements = content.length,
): PageResponse<Patient> {
  return {
    content,
    page,
    size: 10,
    totalElements,
    totalPages: Math.ceil(totalElements / 10),
    first: page === 0,
    last: page >= Math.ceil(totalElements / 10) - 1,
    sort: ['lastName,asc'],
  };
}

describe('PatientGrid', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    localStorage.setItem('patientRecord.accessToken', 'test-token');
    await TestBed.configureTestingModule({
      imports: [PatientGrid],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('loads and displays patients from the backend', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('page')).toBe('0');
    expect(request.request.params.get('size')).toBe('10');
    expect(request.request.params.getAll('sort')).toEqual(['lastName,asc', 'firstName,asc']);
    request.flush(pageResponse([patient], 0, 1));
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('P000001');
    expect(text).toContain('John Doe');
    expect(text).toContain('12/04/1985');
    expect(text).toContain('+61412345000');
    expect(text).toContain('1 patient found');
  });

  it('shows an empty state when no patients match', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock.expectOne((candidate) => candidate.url === '/api/patients').flush(pageResponse([]));
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No patients found');
  });

  it('requests the next server-side page', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient], 0, 11));
    fixture.detectChanges();

    const buttons = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'));
    const next = buttons.find(
      (button) => button.textContent?.trim() === 'Next',
    ) as HTMLButtonElement;
    next.click();

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('page')).toBe('1');
    request.flush(pageResponse([patient], 1, 11));
  });

  it('confirms and deletes a patient', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient], 0, 1));
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    const rowDelete = Array.from(element.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === 'Delete',
    ) as HTMLButtonElement;
    rowDelete.click();
    fixture.detectChanges();

    expect(element.textContent).toContain('Delete patient');
    expect(element.textContent).toContain('John Doe');

    const confirm = Array.from(element.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === 'Delete patient',
    ) as HTMLButtonElement;
    confirm.click();

    const deleteRequest = httpMock.expectOne('/api/patients/P000001');
    expect(deleteRequest.request.method).toBe('DELETE');
    deleteRequest.flush(null);

    const reloadRequest = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(reloadRequest.request.method).toBe('GET');
    reloadRequest.flush(pageResponse([], 0, 0));
    fixture.detectChanges();

    expect(element.textContent).toContain('Patient P000001 deleted successfully.');
  });

  it('sorts by date of birth ascending then descending', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient], 0, 20));
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    const header = Array.from(element.querySelectorAll('button')).find((button) =>
      button.textContent?.includes('Date of birth'),
    ) as HTMLButtonElement;

    header.click();
    let request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('sort')).toBe('dateOfBirth,asc');
    expect(request.request.params.get('page')).toBe('0');
    request.flush(pageResponse([patient], 0, 20));
    fixture.detectChanges();

    header.click();
    request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('sort')).toBe('dateOfBirth,desc');
    request.flush(pageResponse([patient], 0, 20));
  });

  it('changes the server-side page size', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient], 0, 100));
    fixture.detectChanges();

    const select = (fixture.nativeElement as HTMLElement).querySelector<HTMLSelectElement>(
      '.page-size select',
    )!;
    select.value = '20';
    select.dispatchEvent(new Event('change'));

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('size')).toBe('20');
    expect(request.request.params.get('page')).toBe('0');
    request.flush(pageResponse([patient], 0, 100));
  });

  it('jumps to a requested server-side page', () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient], 0, 100));
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    const input = element.querySelector<HTMLInputElement>('#page-jump-input')!;
    input.value = '3';
    input.dispatchEvent(new Event('input'));
    const go = Array.from(element.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === 'Go',
    ) as HTMLButtonElement;
    go.click();

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('page')).toBe('2');
    request.flush(pageResponse([patient], 2, 100));
  });

  it('ignores stale patient search responses', async () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient], 0, 1));
    fixture.detectChanges();

    const input = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>(
      'input[type="search"]',
    )!;
    input.value = 'Smith';
    input.dispatchEvent(new Event('input'));
    await new Promise((resolve) => setTimeout(resolve, 350));

    input.value = 'Sm';
    input.dispatchEvent(new Event('input'));
    await new Promise((resolve) => setTimeout(resolve, 350));

    const searches = httpMock.match(
      (candidate) => candidate.url === '/api/patients' && candidate.params.has('search'),
    );
    expect(searches.length).toBe(2);
    const smithRequest = searches.find((request) => request.request.params.get('search') === 'Smith')!;
    const smRequest = searches.find((request) => request.request.params.get('search') === 'Sm')!;
    const newestPatient = { ...patient, firstName: 'Newest' };

    smRequest.flush(pageResponse([newestPatient], 0, 1));
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Newest Doe');

    smithRequest.flush(pageResponse([], 0, 0));
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Newest Doe');
    expect(text).not.toContain('No patients found');
  });

  it('debounces search input and sends the search term to the backend', async () => {
    const fixture = TestBed.createComponent(PatientGrid);
    fixture.detectChanges();

    httpMock
      .expectOne((candidate) => candidate.url === '/api/patients')
      .flush(pageResponse([patient]));
    fixture.detectChanges();

    const input = (fixture.nativeElement as HTMLElement).querySelector<HTMLInputElement>(
      'input[type="search"]',
    )!;
    input.value = 'Smith';
    input.dispatchEvent(new Event('input'));

    await new Promise((resolve) => setTimeout(resolve, 350));

    const request = httpMock.expectOne((candidate) => candidate.url === '/api/patients');
    expect(request.request.params.get('search')).toBe('Smith');
    expect(request.request.params.get('page')).toBe('0');
    request.flush(pageResponse([], 0, 0));
  });
});
