import { describe, it, expect } from "vitest";
import { skillList, ApiError } from "./api";
describe("profile input", () => {
  it("normalizes separators without inventing skills", () => {
    expect(skillList(" Java, ,SQL,Java, C++ ")).toEqual(["Java", "SQL", "C++"]);
  });
  it("provides actionable conflict and auth errors", () => {
    expect(new ApiError(409, "CONFLICT").message).toContain("Rechargez");
    expect(new ApiError(401, "UNAUTHENTICATED").message).toContain("Connectez");
  });
});
