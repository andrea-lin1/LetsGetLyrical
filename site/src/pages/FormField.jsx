import React from "react";

export const FormField = ({ label, type, id, value, onChange }) => (
    <div className="form-group">
        <label htmlFor={id}>{label}</label>
        <input
            type={type}
            id={id}
            value={value}
            onChange={onChange}
        />
    </div>
);