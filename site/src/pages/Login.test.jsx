import { render, screen, act } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import Login from './Login';
import UserService from '../services/UserService';

const mockNavigate = jest.fn();

jest.mock('../services/UserService');
jest.mock('react-router-dom', () => ({
    ...jest.requireActual('react-router-dom'),
    useNavigate: () => mockNavigate,
}));

const renderWithRouter = (component) => {
    return render(<BrowserRouter>{component}</BrowserRouter>);
};

describe('Login Component', () => {
    beforeEach(() => {
        jest.clearAllMocks();
        localStorage.clear();
    });

    test('renders login form', () => {
        renderWithRouter(<Login />);

        expect(screen.getByText(/Let's Get Lyrical!/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Username/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Password/i)).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /Submit/i })).toBeInTheDocument();
        expect(screen.getByText(/New user\?/i)).toBeInTheDocument();
    });

    test('shows error when form is submitted with empty fields', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Login />);

        const submitButton = screen.getByRole('button', { name: /Submit/i });

        await act(async () => {
            await user.click(submitButton);
        });

        expect(screen.getByText(/Please fill in all fields/i)).toBeInTheDocument();
    });

    test('shows error when login fails with invalid credentials', async () => {
        const user = userEvent.setup();
        UserService.login.mockResolvedValue({ id: -1 });

        renderWithRouter(<Login />);

        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'testuser');
            await user.type(screen.getByLabelText(/Password/i), 'password123');
            await user.click(screen.getByRole('button', { name: /Submit/i }));
        });

        expect(screen.getByText(/Invalid username or password/i)).toBeInTheDocument();
    });

    test('successfully logs in and navigates to song-lookup', async () => {
        const user = userEvent.setup();
        UserService.login.mockResolvedValue({ id: 123 });

        renderWithRouter(<Login />);

        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'testuser');
            await user.type(screen.getByLabelText(/Password/i), 'password123');
            await user.click(screen.getByRole('button', { name: /Submit/i }));
        });

        expect(UserService.login).toHaveBeenCalledWith({
            username: 'testuser',
            password: 'password123'
        });
        expect(localStorage.getItem('userId')).toBe('123');
    });

    test('shows error when login API call throws an error', async () => {
        const user = userEvent.setup();
        UserService.login.mockRejectedValue(new Error('API Error'));

        renderWithRouter(<Login />);

        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'testuser');
            await user.type(screen.getByLabelText(/Password/i), 'password123');
            await user.click(screen.getByRole('button', { name: /Submit/i }));
        });

        expect(screen.getByText(/Login failed/i)).toBeInTheDocument();
    });

    test('username and password inputs update correctly', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Login />);

        const usernameInput = screen.getByLabelText(/Username/i);
        const passwordInput = screen.getByLabelText(/Password/i);

        await act(async () => {
            await user.type(usernameInput, 'testuser');
            await user.type(passwordInput, 'password123');
        });

        expect(usernameInput).toHaveValue('testuser');
        expect(passwordInput).toHaveValue('password123');
    });

    test('user can navigate to signup page', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Login />);

        const signupLink = screen.getByText(/Sign up/i);

        expect(signupLink).toBeInTheDocument();
        expect(signupLink.closest('a')).toHaveAttribute('href', '/signup');
    });

    test('shows locked message if account is currently locked', async () => {
        const user = userEvent.setup();

        const futureTime = Date.now() + 10000;
        const lockedData = {
            attempts: [],
            lockedUntil: futureTime,
        };
        localStorage.setItem('loginAttempts_testuser', JSON.stringify(lockedData));

        renderWithRouter(<Login />);

        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'testuser');
            await user.type(screen.getByLabelText(/Password/i), 'password123');
            await user.click(screen.getByRole('button', { name: /Submit/i }));
        });

        expect(screen.getByText(/Account is locked/i)).toBeInTheDocument();
    });

    test('shows lockout message on third failed attempt', async () => {
        const user = userEvent.setup();

        const now = Date.now();
        const attemptData = {
            attempts: [now - 20000, now - 10000],
            lockedUntil: null,
        };
        localStorage.setItem('loginAttempts_testuser', JSON.stringify(attemptData));

        UserService.login.mockResolvedValue({ id: -1 });

        renderWithRouter(<Login />);

        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'testuser');
            await user.type(screen.getByLabelText(/Password/i), 'wrongpassword');
            await user.click(screen.getByRole('button', { name: /Submit/i }));
        });

        expect(screen.getByText(/Too many failed attempts\. Account locked for 30 seconds\./i)).toBeInTheDocument();
    });
});