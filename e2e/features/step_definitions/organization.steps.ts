import assert from "node:assert/strict";

import { Given, When } from "@cucumber/cucumber";

import { uniqueOrganization } from "../support/test-data";
import { E2EWorld } from "../support/world";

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
