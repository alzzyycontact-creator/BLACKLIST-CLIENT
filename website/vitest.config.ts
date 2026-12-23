import {
  defineWorkersConfig,
  readD1Migrations,
} from "@cloudflare/vitest-pool-workers/config";
export default defineWorkersConfig(async () => ({
  test: {
    include: ["tests/**/*.test.ts"],
    poolOptions: {
      workers: {
        wrangler: { configPath: "./wrangler.jsonc" },
        miniflare: {
          bindings: {
            TEST_MIGRATIONS: await readD1Migrations("./migrations"),
            APP_ORIGIN: "https://blacklist.test",
            DISCORD_CLIENT_ID: "123456789012345678",
            DISCORD_CLIENT_SECRET: "test-secret",
            DISCORD_BOT_TOKEN: "test-token",
            DISCORD_GUILD_ID: "987654321012345678",
            BOT_EVENT_SECRET: "test-only-event-secret-32-characters-long",
            PADDLE_API_KEY: "test-paddle-api-key",
            PADDLE_WEBHOOK_SECRET: "test-paddle-webhook-secret-32chars",
            PADDLE_PRICE_ID: "pri_test_plus",
            PADDLE_PRICE_7D: "pri_test_7d",
            PADDLE_PRICE_LIFETIME: "pri_test_life",
            ADMIN_SECRET: "test-admin-secret-32-characters-long",
          },
        },
      },
    },
  },
}));
