import { render, screen, act } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { BrowserRouter } from 'react-router-dom';
import Signup from './Signup';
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

describe('Signup Component', () => {
    beforeEach(() => {
        jest.clearAllMocks();
    });

    test('renders form elements', () => {
        renderWithRouter(<Signup />);
        expect(screen.getByText(/Let's Get Lyrical!/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Username/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/^Password$/i)).toBeInTheDocument();
        expect(screen.getByLabelText(/Confirm Password/i)).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /Create Account/i })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: /Cancel/i })).toBeInTheDocument();
    });

    test('shows error if fields are empty', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Signup />);
        await act(async () => {
            await user.click(screen.getByRole('button', { name: /Create Account/i }));
        });
        expect(screen.getByText(/Please fill in all fields/i)).toBeInTheDocument();
    });

    test('shows error if passwords do not match', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Signup />);
        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'user');
            await user.type(screen.getByLabelText(/^Password$/i), 'Password123');
            await user.type(screen.getByLabelText(/Confirm Password/i), 'Mismatch123');
            await user.click(screen.getByRole('button', { name: /Create Account/i }));
        });
        expect(screen.getByText(/Passwords do not match/i)).toBeInTheDocument();
    });

    test('shows error if password lacks requirements', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Signup />);
        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'user');
            await user.type(screen.getByLabelText(/^Password$/i), 'password');
            await user.type(screen.getByLabelText(/Confirm Password/i), 'password');
            await user.click(screen.getByRole('button', { name: /Create Account/i }));
        });
        expect(screen.getByText(/Password requires:/i)).toBeInTheDocument();
    });

    test('shows success popup and navigates on OK', async () => {
        const user = userEvent.setup();
        UserService.signup.mockResolvedValue({});

        renderWithRouter(<Signup />);
        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'user');
            await user.type(screen.getByLabelText(/^Password$/i), 'Password123');
            await user.type(screen.getByLabelText(/Confirm Password/i), 'Password123');
            await user.click(screen.getByRole('button', { name: /Create Account/i }));
        });

        expect(await screen.findByText(/Account successfully created/i)).toBeInTheDocument();

        await act(async () => {
            await user.click(screen.getByRole('button', { name: /OK/i }));
        });

        expect(UserService.signup).toHaveBeenCalledWith({
            username: 'user',
            password: 'Password123',
        });
        expect(mockNavigate).toHaveBeenCalledWith('/login');
    });

    test('shows error popup if username is taken', async () => {
        const user = userEvent.setup();
        UserService.signup.mockRejectedValue(new Error('User already exists'));

        renderWithRouter(<Signup />);
        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'existinguser');
            await user.type(screen.getByLabelText(/^Password$/i), 'Password123');
            await user.type(screen.getByLabelText(/Confirm Password/i), 'Password123');
            await user.click(screen.getByRole('button', { name: /Create Account/i }));
        });

        expect(await screen.findByText(/Username is already taken/i)).toBeInTheDocument();
    });

    test('shows error popup for unknown signup error', async () => {
        const user = userEvent.setup();
        UserService.signup.mockRejectedValue(new Error('Something failed'));

        renderWithRouter(<Signup />);
        await act(async () => {
            await user.type(screen.getByLabelText(/Username/i), 'testuser');
            await user.type(screen.getByLabelText(/^Password$/i), 'Password123');
            await user.type(screen.getByLabelText(/Confirm Password/i), 'Password123');
            await user.click(screen.getByRole('button', { name: /Create Account/i }));
        });

        expect(await screen.findByText(/Failed to create account/i)).toBeInTheDocument();
    });

    test('cancel shows confirmation modal and navigates on Yes', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Signup />);
        await act(async () => {
            await user.click(screen.getByRole('button', { name: /Cancel/i }));
        });

        expect(screen.getByText(/Are you sure you want to cancel/i)).toBeInTheDocument();

        await act(async () => {
            await user.click(screen.getByRole('button', { name: /^Yes$/i }));
        });

        expect(mockNavigate).toHaveBeenCalledWith('/login');
    });

    test('cancel shows confirmation modal and closes on No', async () => {
        const user = userEvent.setup();
        renderWithRouter(<Signup />);
        await act(async () => {
            await user.click(screen.getByRole('button', { name: /Cancel/i }));
        });

        expect(screen.getByText(/Are you sure you want to cancel/i)).toBeInTheDocument();

        await act(async () => {
            await user.click(screen.getByRole('button', { name: /^No$/i }));
        });

        expect(screen.queryByText(/Are you sure you want to cancel/i)).not.toBeInTheDocument();
    });

    test('login link points to login page', () => {
        renderWithRouter(<Signup />);
        const link = screen.getByText(/Log in/i);
        expect(link.closest('a')).toHaveAttribute('href', '/login');
    });

});
