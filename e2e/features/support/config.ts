import dotenv from "dotenv";

dotenv.config();

export interface E2EConfig {
  readonly baseUrl: string;
  readonly authServerUrl: string;
  readonly headless: boolean;
  readonly username: string;
  readonly password: string;
  readonly activeOrganizationId?: string;
  readonly invitationSecret?: string;
}

export const config: E2EConfig = {
  baseUrl: process.env.E2E_BASE_URL ?? "http://localhost:8080",
  authServerUrl: process.env.E2E_AUTH_SERVER_URL ?? "http://localhost:9000",
  headless: (process.env.E2E_HEADLESS ?? "true").toLowerCase() !== "false",
  username: process.env.E2E_USERNAME ?? "eonezhang",
  password: process.env.E2E_PASSWORD ?? "12345678",
  activeOrganizationId: process.env.E2E_ACTIVE_ORGANIZATION_ID,
  invitationSecret: process.env.E2E_INVITATION_SECRET
};

export function requireConfigValue(value: string | undefined, name: string): string {
  if (!value) {
    throw new Error(`${name} must be set for this scenario`);
  }

  return value;
}
