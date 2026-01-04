import { useEffect } from "react";
import { useNavigate } from "react-router-dom";

const useAutoLogout = () => {
    const navigate = useNavigate();

    useEffect(() => {
        const timeout = 60 * 1000;
        let timer;

        const resetTimer = () => {
            clearTimeout(timer);
            timer = setTimeout(() => {
                localStorage.removeItem("userId");
                navigate("/login");
            }, timeout);
        };

        const events = ["mousemove", "keydown", "click", "scroll"];
        events.forEach(event => window.addEventListener(event, resetTimer));

        resetTimer();

        return () => {
            clearTimeout(timer);
            events.forEach(event => window.removeEventListener(event, resetTimer));
        };
    }, [navigate]);
};

export default useAutoLogout;
