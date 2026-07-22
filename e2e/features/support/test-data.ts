import type { TestOrganization, TestUser } from "./world";

export function uniqueSuffix(): string {
  return `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
}

export function uniqueUser(prefix = "e2e-user"): TestUser {
  const suffix = uniqueSuffix();

  return {
    username: `${prefix}-${suffix}`,
    email: `${prefix}-${suffix}@example.test`,
    password: "E2ePassword123!"
  };
}

export function uniqueOrganization(): TestOrganization {
  const suffix = uniqueSuffix();

  return {
    name: `E2E Organization ${suffix}`,
    slug: `e2e-org-${suffix}`,
    contactEmail: `org-${suffix}@example.test`,
    description: "Created by the Cucumber Playwright E2E suite."
  };
}
