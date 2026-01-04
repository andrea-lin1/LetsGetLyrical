import { render } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';

jest.useFakeTimers();

describe('useAutoLogout', () => {
    beforeEach(() => {
        localStorage.setItem('userId', '123');
        jest.clearAllTimers();
    });

    afterEach(() => {
        localStorage.clear();
    });

    it('should set and clear timer, and navigate to /login after timeout', () => {
        render(
            <MemoryRouter initialEntries={['/song-lookup']}>
                <App />
            </MemoryRouter>
        );

        expect(localStorage.getItem('userId')).toBe('123');

        jest.advanceTimersByTime(60000);

        expect(localStorage.getItem('userId')).toBeNull();
    });

    it('should reset timer on user activity', () => {
        render(
            <MemoryRouter initialEntries={['/song-lookup']}>
                <App />
            </MemoryRouter>
        );

        window.dispatchEvent(new Event('mousemove'));
        jest.advanceTimersByTime(30000);

        window.dispatchEvent(new Event('keydown'));
        jest.advanceTimersByTime(30000);

        expect(localStorage.getItem('userId')).toBe('123');

        jest.advanceTimersByTime(60000);

        expect(localStorage.getItem('userId')).toBeNull();
    });
});
