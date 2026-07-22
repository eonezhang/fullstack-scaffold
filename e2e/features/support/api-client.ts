import type { APIResponse, BrowserContext } from "@playwright/test";

const XSRF_COOKIE_NAME = "XSRF-TOKEN";
const XSRF_HEADER_NAME = "X-XSRF-TOKEN";

export interface RequestOptions {
  readonly body?: object;
}

export class ApiClient {
  public constructor(
    private readonly context: BrowserContext,
    private readonly baseUrl: string
  ) {}

  public async get(path: string, options: RequestOptions = {}): Promise<APIResponse> {
    return this.context.request.get(path, { headers: await this.headers() });
  }

  public async post(path: string, options: RequestOptions = {}): Promise<APIResponse> {
    return this.context.request.post(path, {
      headers: await this.headers(),
      data: options.body
    });
  }

  private async headers(): Promise<Record<string, string>> {
    const headers: Record<string, string> = {
      Accept: "application/json"
    };
    const csrfToken = await this.csrfToken();

    if (csrfToken) {
      headers[XSRF_HEADER_NAME] = csrfToken;
    }

    return headers;
  }

  private async csrfToken(): Promise<string | undefined> {
    const existingToken = await this.csrfTokenFromCookies();
    if (existingToken) {
      return existingToken;
    }

    await this.context.request.get(`${this.baseUrl}/health`, { failOnStatusCode: false });
    return this.csrfTokenFromCookies();
  }

  private async csrfTokenFromCookies(): Promise<string | undefined> {
    const cookies = await this.context.cookies(this.baseUrl);
    return cookies.find(({ name }) => name === XSRF_COOKIE_NAME)?.value;
  }
}
