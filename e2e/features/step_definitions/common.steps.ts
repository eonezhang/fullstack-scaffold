import assert from "node:assert/strict";

import { Then } from "@cucumber/cucumber";

import { E2EWorld } from "../support/world";

function responseObject(world: E2EWorld): Record<string, unknown> {
  assert(world.responseBody && typeof world.responseBody === "object" && !Array.isArray(world.responseBody));
  return world.responseBody as Record<string, unknown>;
}

Then("the response status should be {int}", function (this: E2EWorld, status: number) {
  assert.equal(this.response?.status(), status);
});

Then("the response should include a field named {string}", function (this: E2EWorld, field: string) {
  assert(Object.hasOwn(responseObject(this), field), `Expected response to include ${field}`);
});

Then("the response field {string} should equal {string}", function (this: E2EWorld, field: string, value: string) {
  assert.equal(responseObject(this)[field], value);
});

Then("the response field {string} should equal the registered user email", function (this: E2EWorld, field: string) {
  assert(this.registeredUser);
  assert.equal(responseObject(this)[field], this.registeredUser.email);
});

Then("the response field {string} should equal the invited user email", function (this: E2EWorld, field: string) {
  assert(this.invitedUserEmail);
  assert.equal(responseObject(this)[field], this.invitedUserEmail);
});

Then("the response body should be an array", function (this: E2EWorld) {
  assert(Array.isArray(this.responseBody), "Expected response body to be an array");
});
