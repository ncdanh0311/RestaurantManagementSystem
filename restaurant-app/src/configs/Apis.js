import axios from "axios";
import cookies from "react-cookies";
export const endpoints = {
  categories: "/categories",
  dishes: "/dishes",
  "chef-dishes": "/secure/chef/dishes",
  login: "/login",
  register: "/register",
  profile: "/secure/profile",
  "add-order": "/secure/orders",
  "order-detail": (orderId) => `/secure/orders/${orderId}`,
  "chef-order-detail": (orderId) => `/secure/chef/orders/${orderId}`,
  tables: "/tables",
  reservations: "/secure/reservations",
  "reservations-user": (userId) => `/secure/reservations/user/${userId}`,
  "reservations-table": (tableId) => `/secure/reservations/table/${tableId}`,
  "reservation-detail": (id) => `/secure/reservations/${id}`,
  "get-orders": "/secure/orders",
  "dish-rating": (dishId) => `/secure/dishes/${dishId}/rating`,
  "update-rating": (dishId) => `/secure/dishes/${dishId}/rating`,
  "dish-ratings": (dishId) => `/dishes/${dishId}/rating`,
  "my-rating": (dishId) => `/secure/dishes/${dishId}/my-rating`,
  "chat-conversations": "/secure/chat/conversations",
  "chat-create-conversation": (recipientId) => `/secure/chat/conversations/${recipientId}`,
  "chat-messages": (conversationId) => `/secure/chat/conversations/${conversationId}/messages`,
  "chat-unread-count": "/secure/chat/unread-count",
};

const apiBaseURL = process.env.REACT_APP_BASE_URL || "http://localhost:8081/api";
const fallbackBaseURL = process.env.REACT_APP_FALLBACK_BASE_URL || "http://localhost:8080/api";

const createApiClient = (config = {}) => {
  const instance = axios.create({
    baseURL: apiBaseURL,
    timeout: 10000,
    ...config,
  });

  instance.interceptors.response.use(
    (response) => response,
    async (error) => {
      const originalRequest = error.config;
      const canRetryFallback =
        fallbackBaseURL &&
        originalRequest &&
        !originalRequest._fallbackRetry &&
        (!error.response || error.code === "ECONNABORTED");

      if (canRetryFallback) {
        originalRequest._fallbackRetry = true;
        originalRequest.baseURL = fallbackBaseURL;
        return instance(originalRequest);
      }

      return Promise.reject(error);
    },
  );

  return instance;
};

export default createApiClient();
export const authApis = (token) => {
  const instance = createApiClient({
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  instance.interceptors.response.use(
    (response) => response,
    async (error) => {
      const originalRequest = error.config;

      if (
        error.response &&
        error.response.status === 401 &&
        !originalRequest._retry
      ) {
        originalRequest._retry = true;

        try {
          const refreshToken = cookies.load("refreshToken");
          if (refreshToken) {
            const res = await axios.post(
              `${apiBaseURL}/refresh-token`,
              {
                refreshToken,
              },
            );
            if (res.status === 200 && res.data.accessToken) {
              const newToken = res.data.accessToken;
              cookies.save("token", newToken, {path: "/"});
              cookies.save("refreshToken", res.data.refreshToken, {path: "/"});
              originalRequest.headers.Authorization = `Bearer ${newToken}`;
              return instance(originalRequest);
            }
          }
        } catch (refreshErr) {
          console.error("Refresh token expired or failed", refreshErr);
          cookies.remove("token");
          cookies.remove("refreshToken");
          window.location.href = "/login";
        }
      }

      return Promise.reject(error);
    },
  );

  return instance;
};
