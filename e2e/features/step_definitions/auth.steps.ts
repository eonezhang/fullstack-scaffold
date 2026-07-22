import assert from "node:assert/strict";

import { Given } from "@cucumber/cucumber";
import { expect } from "@playwright/test";

import { config } from "../support/config";
import { E2EWorld } from "../support/world";

Given("I am logged in as the default user", async function (this: E2EWorld) {
  assert(this.page);

  if (this.loggedIn) {
    return;
  }

  await this.page.goto("/health", { waitUntil: "domcontentloaded" });
  await expect(this.page).toHaveURL(new RegExp(`^${escapeRegExp(config.authServerUrl)}`));

  await this.page.locator('input[name="username"], input#username').fill(config.username);
  await this.page.locator('input[name="password"], input#password').fill(config.password);

  await Promise.all([
    this.page.waitForURL(new RegExp(`^${escapeRegExp(config.baseUrl)}`), { waitUntil: "domcontentloaded" }),
    this.page.locator('button[type="submit"], input[type="submit"]').click()
  ]);

  this.loggedIn = true;
});

function escapeRegExp(value: string): string {
  return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}
