import React from 'react';
import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import '@testing-library/jest-dom';
import SoulmateEnemy from './SoulmateEnemy';

// Mock fetch globally
global.fetch = jest.fn();

describe('SoulmateEnemy Component', () => {
    beforeEach(() => {
        jest.clearAllMocks();
        jest.useFakeTimers();
    });

    afterEach(() => {
        jest.useRealTimers();
    });

    const mockSoulmateData = {
        user: 'John',
        favoriteSongs: [
            { song_title: 'Song 1', artist: 'Artist 1' },
            { song_title: 'Song 2', artist: 'Artist 2' }
        ],
        mutual: true
    };

    const mockEnemyData = {
        user: 'Jane',
        favoriteSongs: [
            { song_title: 'Song 3', artist: 'Artist 3' },
            { song_title: 'Song 4', artist: 'Artist 4' }
        ],
        mutual: true
    };


    it('fetches and displays soulmate data successfully', async () => {
        fetch.mockResolvedValueOnce({
            ok: true,
            json: async () => mockSoulmateData
        });

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        await waitFor(() => {
            expect(screen.getByText(/Your soulmate is:/)).toBeInTheDocument();
            expect(screen.getByText('John')).toBeInTheDocument();
            expect(screen.getByText('Song 1 by Artist 1')).toBeInTheDocument();
            expect(screen.getByText('💘 Mutual Soulmates! 💘')).toBeInTheDocument();
        });

        // Wrap timer advancement in act
        await act(async () => {
            jest.advanceTimersByTime(3000);
        });

        await waitFor(() => {
            expect(screen.queryByText('💘 Mutual Soulmates! 💘')).not.toBeInTheDocument();
        });
    });

    it('fetches and displays enemy data successfully', async () => {
        fetch.mockResolvedValueOnce({
            ok: true,
            json: async () => mockEnemyData
        });

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Enemy'));

        await waitFor(() => {
            expect(screen.getByText(/Your enemy is:/)).toBeInTheDocument();
            expect(screen.getByText('Jane')).toBeInTheDocument();
            expect(screen.getByText('Song 3 by Artist 3')).toBeInTheDocument();
            expect(screen.getByText('💀 Mutual Enemies... 💀')).toBeInTheDocument();
        });

        // Wrap timer advancement in act
        await act(async () => {
            jest.advanceTimersByTime(3000);
        });

        await waitFor(() => {
            expect(screen.queryByText('💀 Mutual Enemies... 💀')).not.toBeInTheDocument();
        });
    });

    it('handles non-mutual relationships', async () => {
        const nonMutualData = { ...mockSoulmateData, mutual: false };
        fetch.mockResolvedValueOnce({
            ok: true,
            json: async () => nonMutualData
        });

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        await waitFor(() => {
            expect(screen.getByText(/Your soulmate is:/)).toBeInTheDocument();
            expect(screen.queryByText('💘 Mutual Soulmates! 💘')).not.toBeInTheDocument();
        });
    });

    it('handles fetch errors', async () => {
        fetch.mockResolvedValueOnce({
            ok: false,
            json: async () => ({ error: 'Server error' })
        });

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        await waitFor(() => {
            expect(screen.getByText('⚠️ Error: Server error')).toBeInTheDocument();
        });
    });

    it('handles network errors', async () => {
        fetch.mockRejectedValueOnce(new Error('Network error'));

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        await waitFor(() => {
            expect(screen.getByText('⚠️ Error: Network error')).toBeInTheDocument();
        });
    });

    it('handles missing data fields', async () => {
        const invalidData = { user: 'Test', favoriteSongs: [] };
        fetch.mockResolvedValueOnce({
            ok: true,
            json: async () => invalidData
        });

        const consoleSpy = jest.spyOn(console, 'warn').mockImplementation(() => {});

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        await waitFor(() => {
            expect(screen.getByText(/Your soulmate is:/)).toBeInTheDocument();
            expect(screen.getByText('Test')).toBeInTheDocument();
        });

        consoleSpy.mockRestore();
    });

    it('displays loading state', async () => {
        fetch.mockImplementationOnce(() => new Promise(() => {})); // Never resolves

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        expect(screen.getByText('Loading...')).toBeInTheDocument();
    });

    it('handles errors with no message', async () => {
        fetch.mockResolvedValueOnce({
            ok: false,
            json: async () => ({}) // No error message
        });

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Soulmate'));

        await waitFor(() => {
            expect(screen.getByText('⚠️ Error: Unknown error')).toBeInTheDocument();
        });
    });

    it('renders navbar links correctly', () => {
        render(<SoulmateEnemy />);

        expect(screen.getByText('Lookup')).toHaveAttribute('href', '/song-lookup');
        expect(screen.getByText('Friends')).toHaveAttribute('href', '/friends');
        expect(screen.getByText('Favorites')).toHaveAttribute('href', '/favorites');
        expect(screen.getByText('Soulmate/Enemy')).toHaveAttribute('href', '/soulmate-enemy');
        expect(screen.getByText('Sign Out')).toHaveAttribute('href', '#');

    });

    it('handles non-mutual enemies', async () => {
        const nonMutualEnemyData = { ...mockEnemyData, mutual: false };
        fetch.mockResolvedValueOnce({
            ok: true,
            json: async () => nonMutualEnemyData
        });

        render(<SoulmateEnemy />);

        fireEvent.click(screen.getByText('Find Enemy'));

        await waitFor(() => {
            expect(screen.getByText(/Your enemy is:/)).toBeInTheDocument();
            expect(screen.queryByText('💀 Mutual Enemies... 💀')).not.toBeInTheDocument();
        });
    });

    it("sign out redirects when signout is successful", async () => {
        const originalLocation = window.location;
        delete window.location;
        window.location = { href: "" };

        fetch.mockResolvedValueOnce({ ok: true }); // signout

        render(<SoulmateEnemy />);

        const signOutLink = screen.getByText("Sign Out");
        fireEvent.click(signOutLink);

        await waitFor(() => {
            expect(window.location.href).toBe("http://localhost:8080/login");
        });

        window.location = originalLocation;
    });

    it("sign out does nothing when signout fails", async () => {
        const originalLocation = window.location;
        delete window.location;
        window.location = { href: "" };

        fetch.mockResolvedValueOnce({ ok: false }); // simulate failed signout

        render(<SoulmateEnemy />);

        const signOutLink = screen.getByText("Sign Out");
        fireEvent.click(signOutLink);

        await waitFor(() => {
            expect(window.location.href).toBe("");
        });

        window.location = originalLocation;
    });

});

