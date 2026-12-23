import { describe, expect, it } from "vitest";
import { percentage } from "./progress";

describe("percentage", () => {
  it("calculates whole-number completion", () => expect(percentage(1, 4)).toBe(25));
  it("handles an empty module", () => expect(percentage(0, 0)).toBe(0));
  it("clamps counts to a valid range", () => expect(percentage(8, 4)).toBe(100));
});
