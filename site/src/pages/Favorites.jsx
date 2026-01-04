import React, { useState, useEffect, useRef } from 'react';
import '../styles/favorites.css';

export const shouldSkipMovingUp = (index) => {
    return index <= 0;
};

export const shouldSkipMovingDown = (index, songsLength) => {
    return index >= songsLength - 1;
};

export const handleApiError = (error, errorMessage, setErrorFunc) => {
    console.error(errorMessage, error);
    setErrorFunc(`Failed to ${errorMessage.toLowerCase()}. Please try again.`);
};

export const validateApiResponse = (response, errorPrefix = "API") => {
    if (!response.ok) {
        throw new Error(`${errorPrefix} error! status: ${response.status}`);
    }
    return response;
};

const Favorites = ({
                       initialShowSongDetails = false,
                       initialSelectedSong = null
                   }) => {
    const [songs, setSongs] = useState([]);
    const [isPrivate, setIsPrivate] = useState(true);
    const [hoveredSong, setHoveredSong] = useState(null);
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);
    const [songToDelete, setSongToDelete] = useState(null);
    const [showDeleteAllConfirm, setShowDeleteAllConfirm] = useState(false);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showSongDetails, setShowSongDetails] = useState(initialShowSongDetails);
    const [selectedSong, setSelectedSong] = useState(initialSelectedSong);
    const [focusedSongIndex, setFocusedSongIndex] = useState(-1);
    const [activeControl, setActiveControl] = useState(null);
    const songRefs = useRef([]);

    const handleSongKeyDown = (e, song, index) => {
        if (e.key === 'Enter' || e.key === ' ') {
            // Space or Enter activates the song details
            e.preventDefault();
            showDetails(song);
        } else if (e.key === 'ArrowRight') {
            // Move focus to the up button
            e.preventDefault();
            setActiveControl('up');
        } else if (e.key === 'ArrowDown' && index < songs.length - 1) {
            // Move focus to the next song
            e.preventDefault();
            songRefs.current[index + 1].focus();
            setFocusedSongIndex(index + 1);
        } else if (e.key === 'ArrowUp' && index > 0) {
            // Move focus to the previous song
            e.preventDefault();
            songRefs.current[index - 1].focus();
            setFocusedSongIndex(index - 1);
        }
    };

    // Add this function to handle button keyboard navigation
    const handleControlKeyDown = (e, control, index) => {
        if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            if (control === 'up') {
                moveSongUp(index);
            } else if (control === 'down') {
                moveSongDown(index);
            } else if (control === 'delete') {
                confirmDelete(songs[index]);
            }
        } else if (e.key === 'ArrowLeft' && control === 'up') {
            // From up button, go back to song
            e.preventDefault();
            songRefs.current[index].focus();
            setActiveControl(null);
        } else if (e.key === 'ArrowRight' && control === 'up') {
            // From up button, go to down button
            e.preventDefault();
            setActiveControl('down');
        } else if (e.key === 'ArrowLeft' && control === 'down') {
            // From down button, go to up button
            e.preventDefault();
            setActiveControl('up');
        } else if (e.key === 'ArrowRight' && control === 'down') {
            // From down button, go to delete button
            e.preventDefault();
            setActiveControl('delete');
        } else if (e.key === 'ArrowLeft' && control === 'delete') {
            // From delete button, go to down button
            e.preventDefault();
            setActiveControl('down');
        }
    };

    const handleSignOut = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch('/api/user/signout', {
                method: 'POST',
                credentials: 'include'
            });
            window.location.href = 'https://localhost:8080/login';
        } catch (error) {

        }
    };

    useEffect(() => {
        const checkAuth = async () => {
            try {
                const response = await fetch('/api/user/check-auth', {
                    credentials: 'include'
                });

                if (!response.ok) {
                    // If not authenticated, redirect to login
                    window.location.href = 'https://localhost:8080/login';
                }
            } catch (error) {
                console.error('Auth check failed:', error);
                window.location.href = 'https://localhost:8080/login';
            }
        };

        checkAuth();
    }, []);

    useEffect(() => {
        fetchUserData();
    }, []);

    useEffect(() => {
        songRefs.current = songRefs.current.slice(0, songs.length);
    }, [songs]);

    const fetchUserData = async () => {
        try {
            setLoading(true);
            const songsResponse = await fetch('/api/user/favorites');
            if (!songsResponse.ok) {
                throw new Error(`HTTP error! status: ${songsResponse.status}`);
            }
            const songsData = await songsResponse.json();
            setSongs(Array.isArray(songsData) ? songsData : []);
            const privacyResponse = await fetch('/api/user/privacy');
            if (!privacyResponse.ok) {
                throw new Error(`HTTP error! status: ${privacyResponse.status}`);
            }
            const privacyData = await privacyResponse.json();
            setIsPrivate(privacyData.favorites_is_private);

            setLoading(false);
        } catch (err) {
            console.error('Error fetching user data:', err);
            setError('Failed to load your favorites. Please try again later.');
            setLoading(false);
            window.location.href = 'https://localhost:8080/login';
        }
    };

    const moveSongUp = async (index) => {
        try {
            // Get the two songs we're swapping
            const songToMoveUp = songs[index];
            const songAbove = songs[index - 1];

            // Perform optimistic UI update
            const newSongs = [...songs];
            [newSongs[index - 1], newSongs[index]] = [newSongs[index], newSongs[index - 1]];
            setSongs(newSongs);

            // Call the API to update the server
            const response = await fetch('/api/user/favorites/reorder', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    songId1: songToMoveUp.song_id,
                    position1: songAbove.position,
                    songId2: songAbove.song_id,
                    position2: songToMoveUp.position
                })
            });
            await fetchUserData();
            return true;
        } catch (error) {

        }
    };

    const moveSongDown = async (index) => {
        try {
            // Get the two songs we're swapping
            const songToMoveDown = songs[index];
            const songBelow = songs[index + 1];

            // Perform optimistic UI update
            const newSongs = [...songs];
            [newSongs[index], newSongs[index + 1]] = [newSongs[index + 1], newSongs[index]];
            setSongs(newSongs);

            // Call the API to update the server
            const response = await fetch('/api/user/favorites/reorder', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    songId1: songToMoveDown.song_id,
                    position1: songBelow.position,  // We want this song to take the position of the one below
                    songId2: songBelow.song_id,
                    position2: songToMoveDown.position  // And vice versa
                })
            });

            // Now refresh data to ensure everything is synced
            await fetchUserData();
            return true;
        } catch (error) {

        }
    };

    const confirmDelete = (song) => {
        setSongToDelete(song);
        setShowDeleteConfirm(true);
    };

    const deleteSongWithExplicitExceptionHandling = async () => {
        try {
            const response = await fetch(`/api/user/favorites/${songToDelete.song_id}`, {
                method: 'DELETE'
            });

            validateApiResponse(response, "Appropriate error message");

            setSongs(songs.filter(song => song.song_id !== songToDelete.song_id));
            setShowDeleteConfirm(false);
            setSongToDelete(null);
        } catch (err) {
            console.error('Error deleting song:', err);
            setError('Failed to delete song. Please try again.');
        }
    };

    const cancelDelete = () => {
        setShowDeleteConfirm(false);
        setSongToDelete(null);
    };

    const confirmDeleteAll = () => {
        setShowDeleteAllConfirm(true);
    };

    const deleteAllSongs = async () => {
        try {
            const response = await fetch('/api/user/favorites', {
                method: 'DELETE'
            });

            validateApiResponse(response, "Appropriate error message");

            setSongs([]);
            setShowDeleteAllConfirm(false);
        } catch (err) {
            console.error('Error deleting all songs:', err);
            setError('Failed to delete all songs. Please try again.');
        }
    };

    const cancelDeleteAll = () => {
        setShowDeleteAllConfirm(false);
    };

    const togglePrivacy = async () => {
        const newPrivacyValue = !isPrivate;

        try {
            const response = await fetch('/api/user/privacy', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    favorites_is_private: newPrivacyValue
                })
            });

            validateApiResponse(response, "Appropriate error message");

            setIsPrivate(newPrivacyValue);
        } catch (err) {
            console.error('Error updating privacy setting:', err);
            setError('Failed to update privacy setting. Please try again.');
        }
    };

    const showDetails = (song) => {
        setSelectedSong(song);
        setShowSongDetails(true);
    };

    const closeDetails = () => {
        setShowSongDetails(false);
        setSelectedSong(null);
    };

    if (loading) {
        return <div className="favorites-container">Loading your favorites...</div>;
    }

    if (error) {
        return <div className="favorites-container">{error}</div>;
    }

    return (
        <>
            <nav className="navbar">
                <div className="nav-left">
                    <a tabIndex={0} href="https://localhost:8080/song-lookup">Lookup</a>
                    <a tabIndex={0} href="https://localhost:8080/friends">Friends</a>
                    <a tabIndex={0} href="https://localhost:8080/favorites">Favorites</a>
                    <a tabIndex={0} href="https://localhost:8080/soulmate-enemy">Soulmate/Enemy</a>
                </div>
                <div className="nav-right">
                    <a tabIndex={0} href="#" onClick={handleSignOut}>Sign Out</a>
                </div>
            </nav>
            <div className="favorites-container">
                <h1 className="favorites-title">Let's Get Lyrical!</h1>
                <h2>Your favorites are: {isPrivate ? "Private" : "Public"}</h2>

                <div className="favorites-controls">
                    <button
                        type="button"
                        tabIndex={0}
                        className="privacy-toggle"
                        onClick={togglePrivacy}
                    >
                        {isPrivate ? "Make Public" : "Make Private"}
                    </button>

                    {songs.length > 0 && (
                        <button
                            type="button"
                            tabIndex={0}
                            className="delete-all-btn"
                            onClick={confirmDeleteAll}
                        >
                            Delete all Favorites
                        </button>
                    )}
                </div>
                {songs.length === 0 ? (
                    <p>No songs in favorites.</p>
                ) : (
                    <ul className="favorites-list">
                        {(Array.isArray(songs) ? songs : []).map((song, index) => (
                            <li
                                key={song.song_id}
                                className={`song-item ${focusedSongIndex === index ? 'focused' : ''}`}
                                onMouseEnter={() => setHoveredSong(song.song_id)}
                                onMouseLeave={() => setHoveredSong(null)}
                            >
                                <div
                                    ref={el => songRefs.current[index] = el}
                                    className="song-title"
                                    onClick={() => showDetails(song)}
                                    onKeyDown={(e) => handleSongKeyDown(e, song, index)}
                                    tabIndex="0"
                                    role="button"
                                    aria-label={`View details for ${song.song_title}`}
                                    onFocus={() => {
                                        setFocusedSongIndex(index);
                                        setHoveredSong(song.song_id);
                                    }}
                                    onBlur={() => {
                                        if (activeControl === null) {
                                            setHoveredSong(null);
                                        }
                                    }}
                                >
                                    {song.song_title}
                                </div>

                                {(hoveredSong === song.song_id || focusedSongIndex === index) && (
                                    <div className="song-controls">
                                        <button
                                            className={`up-btn ${activeControl === 'up' && focusedSongIndex === index ? 'control-focused' : ''}`}
                                            onClick={() => moveSongUp(index)}
                                            onKeyDown={(e) => handleControlKeyDown(e, 'up', index)}
                                            disabled={index === 0}
                                            tabIndex={focusedSongIndex === index ? 0 : -1}
                                            aria-label="Move song up"
                                            onFocus={() => {
                                                setFocusedSongIndex(index);
                                                setActiveControl('up');
                                            }}
                                        >
                                            ↑
                                        </button>

                                        <button
                                            className={`down-btn ${activeControl === 'down' && focusedSongIndex === index ? 'control-focused' : ''}`}
                                            onClick={() => moveSongDown(index)}
                                            onKeyDown={(e) => handleControlKeyDown(e, 'down', index)}
                                            disabled={index === songs.length - 1}
                                            tabIndex={focusedSongIndex === index ? 0 : -1}
                                            aria-label="Move song down"
                                            onFocus={() => {
                                                setFocusedSongIndex(index);
                                                setActiveControl('down');
                                            }}
                                        >
                                            ↓
                                        </button>

                                        <button
                                            className={`delete-btn ${activeControl === 'delete' && focusedSongIndex === index ? 'control-focused' : ''}`}
                                            onClick={() => confirmDelete(song)}
                                            onKeyDown={(e) => handleControlKeyDown(e, 'delete', index)}
                                            tabIndex={focusedSongIndex === index ? 0 : -1}
                                            aria-label="Delete song"
                                            onFocus={() => {
                                                setFocusedSongIndex(index);
                                                setActiveControl('delete');
                                            }}
                                        >
                                            ×
                                        </button>
                                    </div>
                                )}
                            </li>
                        ))}
                    </ul>
                )}
                {/* Delete confirmation popup */}
                {showDeleteConfirm && (
                    <div className="modal-overlay">
                        <div className="confirmation-modal">
                            <p>Are you sure you want to delete this song?</p>
                            <div className="modal-buttons">
                                <button onClick={deleteSongWithExplicitExceptionHandling}>Confirm</button>
                                <button onClick={cancelDelete}>Cancel</button>
                            </div>
                        </div>
                    </div>
                )}

                {/* Delete all confirmation popup */}
                {showDeleteAllConfirm && (
                    <div className="modal-overlay">
                        <div className="confirmation-modal">
                            <p>Are you sure you want to delete all songs?</p>
                            <div className="modal-buttons">
                                <button onClick={deleteAllSongs}>Confirm</button>
                                <button onClick={cancelDeleteAll}>Cancel</button>
                            </div>
                        </div>
                    </div>
                )}

                {/* Song details popup */}
                {showSongDetails && selectedSong && (
                    <div className="modal-overlay">
                        <div className="song-details-modal">
                            <h2>{selectedSong.song_title}</h2>
                            <p><strong>Artist:</strong> {selectedSong.artist}</p>
                            <p><strong>Year:</strong> {selectedSong.year}</p>
                            <button onClick={closeDetails}>Close</button>
                        </div>
                    </div>
                )}
            </div>
            <footer className="footer">
                <div className="team-text">Team 3</div>
            </footer>
        </>
    );
};

export default Favorites;