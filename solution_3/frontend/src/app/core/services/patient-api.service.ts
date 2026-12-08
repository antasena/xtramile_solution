import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_PATH } from '../config/api.config';
import { PageQuery, PageResponse } from '../models/page.model';
import { Patient, PatientRequest, PatientUpdateRequest } from '../models/patient.model';

@Injectable({ providedIn: 'root' })
export class PatientApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_BASE_PATH}/patients`;

  search(query: PageQuery = {}): Observable<PageResponse<Patient>> {
    let params = new HttpParams().set('page', query.page ?? 0).set('size', query.size ?? 10);
    const sorts = Array.isArray(query.sort) ? query.sort : [query.sort ?? 'lastName,asc'];
    for (const sort of sorts) {
      params = params.append('sort', sort);
    }

    const search = query.search?.trim();
    if (search) {
      params = params.set('search', search);
    }

    return this.http.get<PageResponse<Patient>>(this.baseUrl, { params });
  }

  findByPid(pid: string): Observable<Patient> {
    return this.http.get<Patient>(`${this.baseUrl}/${encodeURIComponent(pid)}`);
  }

  create(request: PatientRequest): Observable<Patient> {
    return this.http.post<Patient>(this.baseUrl, request);
  }

  update(pid: string, request: PatientUpdateRequest): Observable<Patient> {
    return this.http.put<Patient>(`${this.baseUrl}/${encodeURIComponent(pid)}`, request);
  }

  delete(pid: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${encodeURIComponent(pid)}`);
  }
}
