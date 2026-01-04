import React from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import Signup from "./pages/Signup";
import Login from "./pages/Login";
import SongLookup from "./pages/SongLookup";
import Favorites from "./pages/Favorites";
import SoulmateEnemy from "./pages/SoulmateEnemy";
import useAutoLogout from "./hooks/useAutoLogout";
import Friends from "./pages/Friends";

function App() {
    useAutoLogout();
    return (
        <div>
            <Routes>
                {/* Root pages */}
                <Route path="/signup" element={<Signup />} />
                <Route path="/login" element={<Login />} />
                <Route path="/song-lookup" element={<SongLookup />} />
                <Route path="/" element={<Login />} />
                <Route path="/favorites" element={<Favorites />} />
                <Route path="/friends" element={<Friends />} />
                <Route path="/soulmate-enemy" element={<SoulmateEnemy />} />
                {/* 404 Page not found redirect */}
                <Route path="*" element={<Navigate to="/login" replace />} />
            </Routes>
        </div>
    );
}

export default App;
