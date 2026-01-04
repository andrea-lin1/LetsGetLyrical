import UserService from './UserService';

global.fetch = jest.fn();

describe('UserService', () => {
    beforeEach(() => {
        fetch.mockClear();
    });

    const testApiMethod = (methodName) => {
        test('should call fetch with correct parameters', async () => {
            const mockResponseData = { id: 1, username: 'user' };
            fetch.mockResolvedValueOnce({
                ok: true,
                json: jest.fn().mockResolvedValueOnce(mockResponseData)
            });

            const userData = { username: 'user', password: 'Hi1' };

            const response = await UserService[methodName](userData);

            expect(fetch).toHaveBeenCalledTimes(1);
            expect(response).toEqual(mockResponseData);
        });

        test('should handle network errors', async () => {
            const networkError = new Error('Network failure');
            fetch.mockRejectedValueOnce(networkError);

            const userData = { username: 'user', password: 'Hi1' };

            await expect(UserService[methodName](userData)).rejects.toThrow('Network failure');
            expect(fetch).toHaveBeenCalledTimes(1);
        });

        test('should handle API errors with error message', async () => {
            const errorScenarios = {
                signup: {
                    error: 'User already exists',
                    status: 400,
                    userData: { username: 'existingUser', password: 'Hi1' }
                },
                login: {
                    error: 'Invalid credentials',
                    status: 401,
                    userData: { username: 'user', password: 'wrongPassword' }
                }
            };

            const scenario = errorScenarios[methodName];
            const errorResponse = {
                error: scenario.error,
                status: scenario.status
            };

            fetch.mockResolvedValueOnce({
                ok: false,
                json: jest.fn().mockResolvedValueOnce(errorResponse)
            });

            await expect(UserService[methodName](scenario.userData)).rejects.toThrow(scenario.error);
            expect(fetch).toHaveBeenCalledTimes(1);
        });

        test('should handle API errors with message property', async () => {
            const errorScenarios = {
                signup: {
                    message: 'Invalid data format',
                    status: 400,
                    userData: { username: '', password: '' }
                },
                login: {
                    message: 'User not found',
                    status: 404,
                    userData: { username: 'nonexistentUser', password: 'Hi1' }
                }
            };

            const scenario = errorScenarios[methodName];
            const errorResponse = {
                message: scenario.message,
                status: scenario.status
            };

            fetch.mockResolvedValueOnce({
                ok: false,
                json: jest.fn().mockResolvedValueOnce(errorResponse)
            });

            await expect(UserService[methodName](scenario.userData)).rejects.toThrow(scenario.message);
            expect(fetch).toHaveBeenCalledTimes(1);
        });

        test('should handle API errors with no specific message', async () => {
            const errorResponse = { status: 500 };

            fetch.mockResolvedValueOnce({
                ok: false,
                json: jest.fn().mockResolvedValueOnce(errorResponse)
            });

            const userData = { username: 'user', password: 'Hi1' };

            await expect(UserService[methodName](userData)).rejects.toThrow('{"status":500}');
            expect(fetch).toHaveBeenCalledTimes(1);
        });
    };

    describe('signup', () => {
        testApiMethod('signup', '/api/user/signup');
    });

    describe('login', () => {
        testApiMethod('login', '/api/user/login');
    });
});
