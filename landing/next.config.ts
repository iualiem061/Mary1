import type { NextConfig } from "next";

const nextConfig: NextConfig = {
  // The gateway sends a different Host header; accept any host.
  allowedDevOrigins: ["*"],
};

export default nextConfig;
