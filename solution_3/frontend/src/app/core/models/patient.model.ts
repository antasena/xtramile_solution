export type Gender = 'MALE' | 'FEMALE' | 'OTHER';

export interface PatientAddress {
  addressLine: string;
  suburb: string;
  state: string;
  postcode: string;
}

export interface Patient {
  pid: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  gender: Gender;
  phoneNumber: string;
  version: number;
  address: PatientAddress;
  createdAt: string;
  updatedAt: string;
}

export interface PatientRequest {
  firstName: string;
  lastName: string;
  dateOfBirth: string;
  gender: Gender;
  phoneNumber: string;
  address: PatientAddress;
}

export interface PatientUpdateRequest extends PatientRequest {
  version: number;
}
