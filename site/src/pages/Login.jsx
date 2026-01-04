import React, {useEffect, useState} from "react";
import { useNavigate, Link } from "react-router-dom";
import UserService from "../services/UserService";
import "../styles/login.css";
import {FormField} from "./FormField";

function Login() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [showPopup, setShowPopup] = useState(false);
    const [popupMessage, setPopupMessage] = useState("");
    const navigate = useNavigate();

    const MAX_ATTEMPTS = 3;
    const ATTEMPT_WINDOW = 60 * 1000;
    const LOCK_DURATION = 30 * 1000;

    const getLoginAttemptData = (username) => {
        const raw = localStorage.getItem(`loginAttempts_${username}`);
        return raw ? JSON.parse(raw) : { attempts: [], lockedUntil: null };
    };

    const updateLoginAttemptData = (username, data) => {
        localStorage.setItem(`loginAttempts_${username}`, JSON.stringify(data));
    };

    const isAccountLocked = (data) => {
        return data.lockedUntil && Date.now() < data.lockedUntil;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setShowPopup(false);

        if (!username || !password) {
            setPopupMessage("Please fill in all fields");
            setShowPopup(true);
            return;
        }

        try {
            const attemptData = getLoginAttemptData(username);

            if (isAccountLocked(attemptData)) {
                setPopupMessage(`Account is locked.`);
                setShowPopup(true);
                return;
            }

            const data = await UserService.login({ username, password });

            if (data.id === -1) {
                const now = Date.now();
                const recentAttempts = attemptData.attempts.filter(
                    (timestamp) => now - timestamp < ATTEMPT_WINDOW
                );
                recentAttempts.push(now);

                if (recentAttempts.length >= MAX_ATTEMPTS) {
                    attemptData.lockedUntil = now + LOCK_DURATION;
                    attemptData.attempts = [];
                    setPopupMessage("Too many failed attempts. Account locked for 30 seconds.");
                } else {
                    attemptData.attempts = recentAttempts;
                    setPopupMessage("Invalid username or password. Please try again.");
                }

                updateLoginAttemptData(username, attemptData);
                setShowPopup(true);
                return;
            }

            localStorage.removeItem(`loginAttempts_${username}`);
            localStorage.setItem("userId", data.id);
            navigate("/song-lookup");
        } catch (error) {
            console.error("Login error:", error);
            setPopupMessage("Login failed. Please try again.");
            setShowPopup(true);
        }
    };

    return (
        <>
            <div className="login-container">
                <div className="login-header">
                    <h1>Let's Get Lyrical!</h1>
                </div>

                <div className="login-form-container">
                    <h2>Login</h2>

                    <form onSubmit={handleSubmit}>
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

                        <button type="submit" tabIndex={0} className="submit-btn1">
                            Submit
                        </button>
                    </form>

                    <div className="signup-link">
                        <p>New user?
                            <Link to="/signup" tabIndex={0} className="signup-link">
                            Sign up
                            </Link></p>
                    </div>
                </div>

                {showPopup && (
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
            </div>
            <footer className="footer">
                <div className="team-text">Team 3</div>
            </footer>
        </>
    );
}

export default Login;