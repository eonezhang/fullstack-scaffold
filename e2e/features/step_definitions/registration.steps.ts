import assert from "node:assert/strict";

import { When } from "@cucumber/cucumber";

import { uniqueUser } from "../support/test-data";
import { E2EWorld } from "../support/world";

When("I register a unique user", async function (this: E2EWorld) {
  assert(this.api);
  this.registeredUser = uniqueUser();
  await this.saveResponse(
    await this.api.post("/users/register", {
      body: this.registeredUser
    })
  );
});

When("I submit an invalid registration request", async function (this: E2EWorld) {
  assert(this.api);
  await this.saveResponse(
    await this.api.post("/users/register", {
      body: {
        username: "",
        email: "not-an-email",
        password: "short"
      }
    })
  );
});
