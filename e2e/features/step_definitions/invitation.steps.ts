import assert from "node:assert/strict";

import { Given, When } from "@cucumber/cucumber";

import { config, requireConfigValue } from "../support/config";
import { uniqueUser } from "../support/test-data";
import { E2EWorld } from "../support/world";

Given("I know an active organization id", function (this: E2EWorld) {
  this.activeOrganizationId = requireConfigValue(config.activeOrganizationId, "E2E_ACTIVE_ORGANIZATION_ID");
});

Given("I know an invitation token", function (this: E2EWorld) {
  this.invitationSecret = requireConfigValue(config.invitationSecret, "E2E_INVITATION_SECRET");
});

When("I invite a unique user as an organization administrator", async function (this: E2EWorld) {
  assert(this.api);
  this.invitedUserEmail = uniqueUser("e2e-invitee").email;
  await this.saveResponse(
    await this.api.post(`/organizations/${this.activeOrganizationId}/invitations`, {
      body: {
        email: this.invitedUserEmail,
        role: "MEMBER"
      }
    })
  );
});

When("I list invitations as an organization administrator", async function (this: E2EWorld) {
  assert(this.api);
  await this.saveResponse(await this.api.get(`/organizations/${this.activeOrganizationId}/invitations`));
});

When("I accept the invitation with the authenticated session", async function (this: E2EWorld) {
  assert(this.api);
  await this.saveResponse(await this.api.post(`/organization-invitations/${this.invitationSecret}/acceptance`));
});
