export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  sort: string[];
}

export interface PageQuery {
  page?: number;
  size?: number;
  sort?: string | string[];
  search?: string;
}
