import assert from "node:assert/strict";

import { Given, Then, When } from "@cucumber/cucumber";

import { uniqueOrganization } from "../support/test-data";
import { E2EWorld } from "../support/world";

const APPROVAL_TIMEOUT_MS = 10_000;
const APPROVAL_POLL_INTERVAL_MS = 500;

Given("I submitted a unique organization application", async function (this: E2EWorld) {
  await submitOrganizationApplication(this);
});

When("I submit a unique organization application", async function (this: E2EWorld) {
  await submitOrganizationApplication(this);
});

When("I approve the current organization as a system administrator", async function (this: E2EWorld) {
  assert(this.api);
  assert(this.organizationId);
  await this.saveResponse(await this.api.post(`/organizations/${this.organizationId}/approval`));
});

When("I reject the current organization as a system administrator", async function (this: E2EWorld) {
  assert(this.api);
  assert(this.organizationId);
  await this.saveResponse(
    await this.api.post(`/organizations/${this.organizationId}/rejection`, {
      body: {
        reason: "Rejected by E2E coverage."
      }
    })
  );
});

Then("the current organization should eventually be approved", async function (this: E2EWorld) {
  assert(this.api);
  assert(this.organizationId);

  const deadline = Date.now() + APPROVAL_TIMEOUT_MS;
  do {
    await this.saveResponse(await this.api.get(`/organizations/${this.organizationId}`));
    if (organizationStatus(this.responseBody) === "APPROVED") {
      return;
    }
    await delay(APPROVAL_POLL_INTERVAL_MS);
  } while (Date.now() < deadline);

  assert.equal(organizationStatus(this.responseBody), "APPROVED");
});

async function submitOrganizationApplication(world: E2EWorld): Promise<void> {
  assert(world.api);
  world.organization = uniqueOrganization();
  await world.saveResponse(
    await world.api.post("/organizations/applications", {
      body: world.organization
    })
  );

  if (world.response?.ok() && world.responseBody && typeof world.responseBody === "object") {
    const id = (world.responseBody as Record<string, unknown>).id;
    world.organizationId = String(id);
  }
}

function organizationStatus(responseBody: unknown): unknown {
  assert(responseBody && typeof responseBody === "object" && !Array.isArray(responseBody));
  return (responseBody as Record<string, unknown>).status;
}

function delay(milliseconds: number): Promise<void> {
  return new Promise(resolve => {
    setTimeout(resolve, milliseconds);
  });
}
