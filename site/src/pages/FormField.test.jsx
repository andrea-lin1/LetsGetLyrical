import React from 'react';
import { render, screen, fireEvent } from '@testing-library/react';
import { FormField } from './FormField';

describe('FormField Component', () => {
    const defaultProps = {
        label: 'Username',
        type: 'text',
        id: 'username',
        value: '',
        onChange: jest.fn()
    };

    beforeEach(() => {
        jest.clearAllMocks();
    });

    test('renders the label with correct text', () => {
        render(<FormField {...defaultProps} />);
        const labelElement = screen.getByText('Username');
        expect(labelElement).toBeInTheDocument();
    });

    test('renders an input as correct type', () => {
        render(<FormField {...defaultProps} />);
        const inputElement = screen.getByRole('textbox');
        expect(inputElement).toHaveAttribute('type', 'text');
    });

    test('renders an input as correct id', () => {
        render(<FormField {...defaultProps} />);
        const inputElement = screen.getByRole('textbox');
        expect(inputElement).toHaveAttribute('id', 'username');
    });

    test('htmlAtt matches id', () => {
        render(<FormField {...defaultProps} />);
        const labelElement = screen.getByText('Username');
        expect(labelElement).toHaveAttribute('for', 'username');
    });

    test('input has the provided value', () => {
        render(<FormField {...defaultProps} value="testuser" />);
        const inputElement = screen.getByRole('textbox');
        expect(inputElement).toHaveValue('testuser');
    });

    test('onChange callback when input value changes', () => {
        const onChangeMock = jest.fn();
        render(<FormField {...defaultProps} onChange={onChangeMock} />);
        const inputElement = screen.getByRole('textbox');
        fireEvent.change(inputElement, { target: { value: 'newvalue' } });
        expect(onChangeMock).toHaveBeenCalledTimes(1); //checking htat it has been called once
    });

    test('renders password input correctly', () => {
        render(
            <FormField
                label="Password"
                type="password"
                id="password"
                value=""
                onChange={jest.fn()}
            />
        );
        const passwordInput = screen.getByLabelText('Password');
        expect(passwordInput).toHaveAttribute('type', 'password');
    });

    test('correct class wrapped for div', () => {
        const { container } = render(<FormField {...defaultProps} />);
        const formGroupDiv = container.querySelector('.form-group');
        expect(formGroupDiv).toBeInTheDocument();
        expect(formGroupDiv).toContainElement(screen.getByText('Username'));
        expect(formGroupDiv).toContainElement(screen.getByRole('textbox'));
    });

    test('supports inputs that are numerical', () => {
        render(
            <FormField
                label="Age"
                type="number"
                id="age"
                value="25"
                onChange={jest.fn()}
            />
        );

        const numberInput = screen.getByLabelText('Age');
        expect(numberInput).toHaveAttribute('type', 'number');
        expect(numberInput).toHaveValue(25);
    });

    test('handles different label texts correctly', () => {
        const { rerender } = render(<FormField {...defaultProps} />);
        expect(screen.getByText('Username')).toBeInTheDocument();

        rerender(<FormField {...defaultProps} label="Email" />);
        expect(screen.getByText('Email')).toBeInTheDocument();
    });
});