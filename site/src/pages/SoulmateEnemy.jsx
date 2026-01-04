
import React, { useState, useEffect } from 'react';
import '../styles/soulmatenemy.css';


const SoulmateEnemy = () => {
    const [soulmateData, setSoulmateData] = useState(null);
    const [enemyData, setEnemyData] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [displayOverlay, setDisplayOverlay] = useState(false);
    const[typeMutual, setTypeMutual] = useState(null);

    // useEffect(() => {
    //     const checkAuth = async () => {
    //         try {
    //             const response = await fetch('/api/user/check-auth', {
    //                 credentials: 'include'
    //             });
    //
    //             if (!response.ok) {
    //                 // If not authenticated, redirect to login
    //                 window.location.href = 'https://localhost:8080/login';
    //             }
    //         } catch (error) {
    //             console.error('Auth check failed:', error);
    //             window.location.href = 'https://localhost:8080/login';
    //         }
    //     };
    //
    //     checkAuth();
    // }, []);

    const handleSignOut = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch('/api/user/signout', {
                method: 'POST',
                credentials: 'include'
            });
            if (response.ok) {
                window.location.href = 'http://localhost:8080/login';
            }
        } catch (error) {}
    };

    const fetchMatch = async (type) => {
        setLoading(true);
        setError(null);

        try {
            const endpoint = `/api/user/${type}`;
            const response = await fetch(endpoint, {
                method: 'GET',
                credentials: 'include'
            });


            if (!response.ok) {
                const errorData = await response.json();
                console.error(`Server responded with error:`, errorData);
                throw new Error(errorData.error || 'Unknown error');
            }

            const data = await response.json();
            console.log(`Response data for ${type}:`, data);

            if (type === 'soulmate') {
                setSoulmateData(data);
                if (data?.mutual) {
                    setTypeMutual("soulmate");
                    setDisplayOverlay(true);
                    setTimeout(() => setDisplayOverlay(false), 3000); //making overlay temporary
                }
            } else {
                setEnemyData(data);
                if (data?.mutual) {
                    setTypeMutual("enemy");
                    setDisplayOverlay(true);
                    setTimeout(() => setDisplayOverlay(false), 3000); //making overlay temporary
                }
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    };

    return (
        <>
            <nav className="navbar">
                <div className="nav-left">
                    <a tabIndex={0} href="/song-lookup">Lookup</a>
                    <a tabIndex={0} href="/friends">Friends</a>
                    <a tabIndex={0} href="/favorites">Favorites</a>
                    <a tabIndex={0} href="/soulmate-enemy">Soulmate/Enemy</a>
                </div>
                <div className="nav-right">
                    <a tabIndex={0} href="#" onClick={handleSignOut}>Sign Out</a>
                </div>
            </nav>

            <div className="soulmate-container">
                <div className="soulmate-header">
                <h1>Let’s Get Lyrical!</h1>
                </div>

                <div className="soulmate-buttons">
                    <button className="submit-btn" tabIndex={0} onClick={() => fetchMatch('soulmate')}>
                        Find Soulmate
                    </button>
                </div>

                {soulmateData && (
                    <div className="match-result">
                        <p>Your soulmate is: <strong>{soulmateData.user}</strong></p>
                        <p><strong>{soulmateData.user}’s favorites list:</strong></p>
                        <ul className="favorites-list">
                            {soulmateData.favoriteSongs.map((song, index) => (
                                <li key={index}>{song.song_title} by {song.artist}</li>
                            ))}
                        </ul>
                    </div>
                )}

                <div className="soulmate-buttons">
                    <button className="submit-btn" tabIndex={0} onClick={() => fetchMatch('enemy')}>
                        Find Enemy
                    </button>
                </div>

                {enemyData && (
                    <div className="match-result">
                        <p>Your enemy is: <strong>{enemyData.user}</strong></p>
                        <p><strong>{enemyData.user}’s favorites list:</strong></p>
                        <ul className="favorites-list">
                            {enemyData.favoriteSongs.map((song, index) => (
                                <li key={index}>{song.song_title} by {song.artist}</li>
                            ))}
                        </ul>
                    </div>
                )}

                {loading && <p>Loading...</p>}
                {error && <p className="error-message">⚠️ Error: {error}</p>}
                {displayOverlay && (
                    <div className={`mutual-overlay ${typeMutual}`}>
                        {typeMutual === 'soulmate' ? '💘 Mutual Soulmates! 💘' : '💀 Mutual Enemies... 💀'}
                    </div>
                )}
            </div>
            <footer className="footer">
                <div className="team-text">Team 3</div>
            </footer>
        </>
    );
};

export default SoulmateEnemy;


