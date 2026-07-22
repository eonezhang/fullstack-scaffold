import { After, Before } from "@cucumber/cucumber";
import { chromium } from "@playwright/test";

import { ApiClient } from "./api-client";
import { config } from "./config";
import { E2EWorld } from "./world";

Before(async function (this: E2EWorld) {
  this.browser = await chromium.launch({ headless: config.headless });
  this.context = await this.browser.newContext({ baseURL: config.baseUrl });
  this.page = await this.context.newPage();
  this.api = new ApiClient(this.context, config.baseUrl);
});

After(async function (this: E2EWorld) {
  await this.context?.close();
  await this.browser?.close();
});
