import React, {useEffect, useState} from "react";
import { useNavigate, Link } from "react-router-dom";
import UserService from "../services/UserService";
import "../styles/signup.css";
import {FormField} from "./FormField";

function Signup() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [popupMessage, setPopupMessage] = useState("");
    const [showErrorPopup, setShowErrorPopup] = useState(false);
    const [showSuccessPopup, setShowSuccessPopup] = useState(false);
    const [showCancelPopup, setShowCancelPopup] = useState(false);
    const navigate = useNavigate();

    const validatePassword = (password) => {
        const hasUpperCase = /[A-Z]/.test(password);
        const hasLowerCase = /[a-z]/.test(password);
        const hasNumber = /[0-9]/.test(password);
        return hasUpperCase && hasLowerCase && hasNumber;
    };

    const handleCreateAccount = async (e) => {
        e.preventDefault();

        if (!username || !password || !confirmPassword) {
            setPopupMessage("Please fill in all fields.");
            setShowErrorPopup(true);
            return;
        }

        if (password !== confirmPassword) {
            setPopupMessage("Passwords do not match. Please try again.");
            setShowErrorPopup(true);
            return;
        }

        if (!validatePassword(password)) {
            setPopupMessage("Password requires:\nat least 1 uppercase letter\nat least 1 lowercase letter\nat least 1 number");
            setShowErrorPopup(true);
            return;
        }

        try {
            await UserService.signup({ username, password });
            setShowSuccessPopup(true);
        } catch (error) {
            if (error.message && error.message.includes("User already exists")) {
                setPopupMessage("Username is already taken. Please choose a different username.");
            } else {
                setPopupMessage("Failed to create account. Please try again.");
            }
            setShowErrorPopup(true);
        }
    };

    const handleCancel = () => {
        setShowCancelPopup(true);
    };

    return (
        <>
            <div className="signup-container">
                <div className="signup-header">
                    <h1>Let's Get Lyrical!</h1>
                </div>

                <div className="signup-form-container">
                    <h2>Sign Up</h2>
                    <form>
                        <FormField
                            label="Username"
                            type="text"
                            id="username"
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                        />
                        <FormField
                            label="Password"
                            type="password"
                            id="password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                        />
                        <FormField
                            label="Confirm Password"
                            type="password"
                            id="confirmPassword"
                            value={confirmPassword}
                            onChange={(e) => setConfirmPassword(e.target.value)}
                        />

                        <div className="button-row">
                            <button className="submit-btn" tabIndex={0} onClick={handleCreateAccount}>Create Account</button>
                            <button type="button" className="submit-btn cancel" tabIndex={0} onClick={handleCancel}>Cancel</button>
                        </div>
                    </form>

                    <div className="login-link">
                        <p>Already have an account?
                            <Link to="/login"
                            className="login-link__anchor"
                            tabIndex={0}>
                            Log in
                            </Link></p>
                    </div>
                </div>

                {showErrorPopup && (
                    <div className="popup-overlay">
                        <div className="popup-content">
                            <div className="popup-message">
                                {popupMessage.split('\n').map((line, i) => (
                                    <p key={i}>{line}</p>
                                ))}
                            </div>
                        </div>
                    </div>
                )}

                {showSuccessPopup && (
                    <div className="modal-backdrop">
                        <div className="modal">
                            <h4>Account successfully created!</h4>
                            <button className="modal-btn" onClick={() => navigate("/login")}>OK</button>
                        </div>
                    </div>
                )}

                {showCancelPopup && (
                    <div className="modal-backdrop">
                        <div className="modal">
                            <h4>Are you sure you want to cancel?</h4>
                            <div className="confirm-buttons">
                                <button className="modal-btn" onClick={() => navigate("/login")}>Yes</button>
                                <button className="modal-btn cancel" onClick={() => setShowCancelPopup(false)}>No
                                </button>
                            </div>
                        </div>
                    </div>
                )}
            </div>
            <footer className="footer">
                <div className="team-text">Team 3</div>
            </footer>
        </>
    );
}

export default Signup;