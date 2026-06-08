import {render, screen} from "@testing-library/react";
import App from "./App";

jest.mock("react-cookies", () => ({
  load: jest.fn(),
  save: jest.fn(),
  remove: jest.fn(),
}));

jest.mock("./configs/Apis", () => ({
  __esModule: true,
  default: {
    get: jest.fn(() =>
      Promise.resolve({
        data: {
          content: [],
          totalPages: 0,
        },
      }),
    ),
  },
  authApis: jest.fn(() => ({
    get: jest.fn(() => Promise.resolve({data: null})),
  })),
  endpoints: {
    categories: "/categories",
    dishes: "/dishes",
    profile: "/secure/profile",
  },
}));

jest.mock("antd", () => ({
  message: {
    error: jest.fn(),
    success: jest.fn(),
  },
  notification: {
    error: jest.fn(),
    success: jest.fn(),
  },
  Alert: ({children}) => <div role="alert">{children}</div>,
}));

test("renders restaurant app", () => {
  window.history.pushState({}, "", "/login");

  render(<App />);

  expect(screen.getAllByText(/eRestaurant/i).length).toBeGreaterThan(0);
});
