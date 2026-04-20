import axios from "axios";
import { clearToken, getToken } from "../auth/tokenStorage";
import { API_BASE_URL } from "./endpoints";

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    "Content-Type": "application/json",
  },
});

axiosClient.interceptors.request.use((config) => {
  const token = getToken();
  const raw = config.url || "";
  const path = raw.split("?")[0];
  const isAuthEndpoint = path.includes("/api/auth/");
  if (token && !isAuthEndpoint) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const hadToken = Boolean(getToken());
      clearToken();
      if (hadToken) {
        window.dispatchEvent(new Event("fabrika:auth-expired"));
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
