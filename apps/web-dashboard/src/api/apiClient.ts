export type HttpMethod =
  | "GET"
  | "POST"
  | "PUT"
  | "PATCH"
  | "DELETE";

export interface ApiError {
  status: number;
  code: string;
  message: string;
  details?: unknown;
}

export interface RequestOptions {
  method?: HttpMethod;
  body?: unknown;
  signal?: AbortSignal;
  headers?: Record<string, string>;
}

export class ApiClient {
  private readonly baseUrl: string;

  constructor(
    baseUrl = import.meta.env.VITE_API_BASE_URL || "/api/v1",
  ) {
    this.baseUrl = baseUrl.replace(/\/+$/, "");
  }

  async request<T>(
    path: string,
    options: RequestOptions = {},
  ): Promise<T> {
    const response = await fetch(
      `${this.baseUrl}/${path.replace(/^\/+/, "")}`,
      {
        method: options.method ?? "GET",
        signal: options.signal,
        credentials: "include",
        headers: {
          Accept: "application/json",
          ...(options.body !== undefined
            ? { "Content-Type": "application/json" }
            : {}),
          ...options.headers,
        },
        body:
          options.body === undefined
            ? undefined
            : JSON.stringify(options.body),
      },
    );

    if (response.ok) {
      if (response.status === 204) {
        return undefined as T;
      }

      return (await response.json()) as T;
    }

    let payload: Partial<ApiError> = {};

    try {
      payload = (await response.json()) as Partial<ApiError>;
    } catch {
      // Preserve HTTP status when the backend did not return JSON.
    }

    throw new Error(
      payload.message ||
        `API request failed with status ${response.status}`,
    );
  }

  get<T>(
    path: string,
    signal?: AbortSignal,
  ): Promise<T> {
    return this.request<T>(path, {
      method: "GET",
      signal,
    });
  }

  post<T>(
    path: string,
    body: unknown,
    signal?: AbortSignal,
  ): Promise<T> {
    return this.request<T>(path, {
      method: "POST",
      body,
      signal,
    });
  }

  put<T>(
    path: string,
    body: unknown,
    signal?: AbortSignal,
  ): Promise<T> {
    return this.request<T>(path, {
      method: "PUT",
      body,
      signal,
    });
  }

  patch<T>(
    path: string,
    body: unknown,
    signal?: AbortSignal,
  ): Promise<T> {
    return this.request<T>(path, {
      method: "PATCH",
      body,
      signal,
    });
  }

  delete<T>(
    path: string,
    signal?: AbortSignal,
  ): Promise<T> {
    return this.request<T>(path, {
      method: "DELETE",
      signal,
    });
  }
}

export const apiClient = new ApiClient();