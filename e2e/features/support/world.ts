import { setWorldConstructor, World } from "@cucumber/cucumber";
import type { APIResponse, Browser, BrowserContext, Page } from "@playwright/test";

import { ApiClient } from "./api-client";

export interface TestUser {
  readonly username: string;
  readonly email: string;
  readonly password: string;
}

export interface TestOrganization {
  readonly name: string;
  readonly slug: string;
  readonly contactEmail: string;
  readonly description: string;
}

export class E2EWorld extends World {
  public browser?: Browser;
  public context?: BrowserContext;
  public page?: Page;
  public api?: ApiClient;
  public response?: APIResponse;
  public responseBody?: unknown;
  public registeredUser?: TestUser;
  public invitedUserEmail?: string;
  public organization?: TestOrganization;
  public organizationId?: string;
  public activeOrganizationId?: string;
  public invitationSecret?: string;
  public loggedIn = false;

  public async saveResponse(response: APIResponse): Promise<void> {
    this.response = response;

    const contentType = response.headers()["content-type"] ?? "";
    this.responseBody = contentType.includes("application/json") ? await response.json() : await response.text();
  }
}

setWorldConstructor(E2EWorld);
