import http from "k6/http";
import { check, sleep } from "k6";
import { Trend, Rate } from "k6/metrics";

export const submitLatency = new Trend("transaction_submit_latency");
export const submitErrors = new Rate("transaction_submit_errors");

export const options = {
  scenarios: {
    steady: {
      executor: "constant-arrival-rate",
      rate: Number(__ENV.TPS || 25),
      timeUnit: "1s",
      duration: __ENV.DURATION || "1m",
      preAllocatedVUs: 20,
      maxVUs: 100,
    },
  },
  thresholds: {
    http_req_failed: ["rate<0.05"],
  },
};

const baseUrl = __ENV.BASE_URL || "http://localhost:8080";
const accountId = "11111111-1111-1111-1111-111111111111";
const cardId = "22222222-2222-2222-2222-222222222222";

function uuid() {
  const hex = "0123456789abcdef";
  const lengths = [8, 4, 4, 4, 12];
  return lengths.map((length) => Array.from({ length }, () => hex[Math.floor(Math.random() * 16)]).join("")).join("-");
}

export default function () {
  const amount = Math.floor(Math.random() * 200) + 10;
  const payload = JSON.stringify({
    accountId,
    cardId,
    merchantId: uuid(),
    merchantCategory: "GROCERY",
    amount: `${amount}.00`,
    timestamp: new Date().toISOString(),
    latitude: 40.7128,
    longitude: -74.006,
    country: "US",
    transactionType: "PURCHASE",
    transactionChannel: "ONLINE",
  });

  const res = http.post(`${baseUrl}/api/v1/transactions`, payload, {
    headers: { "Content-Type": "application/json" },
  });

  submitLatency.add(res.timings.duration);
  submitErrors.add(res.status >= 400);
  check(res, {
    "accepted": (r) => r.status === 202,
  });
  sleep(0.01);
}
