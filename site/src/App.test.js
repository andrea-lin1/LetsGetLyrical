import React from "react";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import App from "./App";
import "@testing-library/jest-dom";

jest.mock("./pages/Signup", () => () => <div data-testid="signup-page">Signup Page</div>);
jest.mock("./pages/Login", () => () => <div data-testid="login-page">Login Page</div>);
jest.mock("./pages/SongLookup", () => () => <div data-testid="song-lookup-page">Song Lookup Page</div>);

describe("App", () => {
    test("renders login page on default route", () => {
        render(
            <MemoryRouter initialEntries={["/"]}>
                <App />
            </MemoryRouter>
        );

        expect(screen.getByTestId("login-page")).toBeInTheDocument();
    });

    test("renders signup page on /signup route", () => {
        render(
            <MemoryRouter initialEntries={["/signup"]}>
                <App />
            </MemoryRouter>
        );

        expect(screen.getByTestId("signup-page")).toBeInTheDocument();
    });

    test("renders login page on /login route", () => {
        render(
            <MemoryRouter initialEntries={["/login"]}>
                <App />
            </MemoryRouter>
        );

        expect(screen.getByTestId("login-page")).toBeInTheDocument();
    });

    test("renders song lookup page on /song-lookup route", () => {
        render(
            <MemoryRouter initialEntries={["/song-lookup"]}>
                <App />
            </MemoryRouter>
        );

        expect(screen.getByTestId("song-lookup-page")).toBeInTheDocument();
    });

    test("redirects to login page for unknown routes", () => {
        render(
            <MemoryRouter initialEntries={["/unknown-route"]}>
                <App />
            </MemoryRouter>
        );

        expect(screen.getByTestId("login-page")).toBeInTheDocument();
    });
});