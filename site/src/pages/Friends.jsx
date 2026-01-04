import React, { useEffect, useState } from 'react';
import "../styles/friends.css";
import { FormField } from "./FormField";
import { validateApiResponse } from "./Favorites";

function Friends() {
    const [friendUsername, setFriendUsername] = useState("");
    const [friends, setFriends] = useState([]);
    const [searchCompareName, setSearchCompareName] = useState("");
    const [selectedFriends, setSelectedFriends] = useState([]);
    const [errorMessage, setErrorMessage] = useState("");
    const [favoritesMap, setFavoritesMap] = useState({});
    const [isReversed, setIsReversed] = useState(false);
    const [popupVisible, setPopupVisible] = useState(false);
    const [popupData, setPopupData] = useState({ song: "", artist: "", year: "" });
    const [usersPopupVisible, setUsersPopupVisible] = useState(false);
    const [usersPopupData, setUsersPopupData] = useState({ song: "", users: [] });
    const [songToUsersMap, setSongToUsersMap] = useState({});

    const fetchFriends = async () => {
        try {
            const response = await fetch("/api/user/friends");
            const data = await response.json();
            setFriends(data);
        } catch (err) {
            console.error('Error fetching friends:', err);
        }
    };

    useEffect(() => {
        fetchFriends();
    }, []);

    useEffect(() => {
        const checkAuth = async () => {
            try {
                const response = await fetch('/api/user/check-auth', { credentials: 'include' });
                if (!response.ok) {
                    window.location.href = 'https://localhost:8080/login';
                }
            } catch (error) {
                console.error('Auth check failed:', error);
                window.location.href = 'https://localhost:8080/login';
            }
        };
        checkAuth();
    }, []);

    const handleSignOut = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch('/api/user/signout', {
                method: 'POST',
                credentials: 'include'
            });
            if (response.ok) {
                window.location.href = 'https://localhost:8080/login';
            }
        } catch (error) {}
    };

    const handleAddFriend = async (e) => {
        e.preventDefault();
        try {
            const response = await fetch("/api/user/addfriend", {
                method: "PATCH",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ friendName: friendUsername })
            });
            validateApiResponse(response, "Couldn't add friend");
            await fetchFriends();
            setFriendUsername("");
        } catch (err) {
            console.error('Error adding friend:', err);
        }
    };

    const handleSelectCompareFriend = async () => {
        const trimmedInput = searchCompareName.trim();
        if (!trimmedInput) {
            setErrorMessage("Please enter a friend's username.");
            return;
        }
        if (!friends.includes(trimmedInput)) {
            setErrorMessage("User not in your friends list.");
            return;
        }
        if (selectedFriends.includes(trimmedInput)) {
            setErrorMessage("");
            return;
        }
        try {
            const response = await fetch(`/api/user/checkFavoritesPrivacy?username=${encodeURIComponent(trimmedInput)}`);
            const data = await response.json();
            if (data.isPrivate) {
                setErrorMessage("This user's favorites are private.");
                return;
            }
            setSelectedFriends([...selectedFriends, trimmedInput]);
            setErrorMessage("");
            setSearchCompareName("");
        } catch (err) {
            console.error('Error checking privacy:', err);
            setErrorMessage("Server error. Please try again.");
        }
    };

    const handleCompare = async () => {
        try {
            const currentUsernameResponse = await fetch("/api/user/current-username");
            const currentUsernameData = await currentUsernameResponse.json();
            if (!currentUsernameResponse.ok) {
                console.error("Failed to fetch current username");
                return;
            }
            const currentUsername = currentUsernameData.username;
            const allFavorites = {};
            const songToUsers = {};

            const currentUserFavoritesResponse = await fetch(`/api/user/current-favorites?username=${encodeURIComponent(currentUsername)}`);
            const currentUserFavorites = await currentUserFavoritesResponse.json();
            currentUserFavorites.forEach(song => {
                allFavorites[song] = (allFavorites[song] || 0) + 1;
                if (!songToUsers[song]) {
                    songToUsers[song] = [];
                }
                songToUsers[song].push(currentUsername);
            });

            for (const friend of selectedFriends) {
                try {
                    const response = await fetch(`/api/user/friend-favorites?username=${encodeURIComponent(friend)}`);
                    const songs = await response.json();
                    songs.forEach(song => {
                        allFavorites[song] = (allFavorites[song] || 0) + 1;
                        if (!songToUsers[song]) {
                            songToUsers[song] = [];
                        }
                        songToUsers[song].push(friend);
                    });
                } catch (err) {
                    console.error(`Error fetching favorites for ${friend}:`, err);
                }
            }
            setFavoritesMap(allFavorites);
            setSongToUsersMap(songToUsers);
            setIsReversed(false);
        } catch (error) {
            console.error("Error during comparison:", error);
        }
    };

    const handleReverseOrder = () => {
        setIsReversed(!isReversed);
    };

    const handleSongClick = async (songTitle) => {
        try {
            const response = await fetch(`/api/user/song-metadata?songTitle=${encodeURIComponent(songTitle)}`);
            if (!response.ok) {
                throw new Error("Failed to fetch song metadata");
            }
            const data = await response.json();
            setPopupData({ song: songTitle, artist: data.artist, year: data.year });
            setPopupVisible(true);
        } catch (error) {
            console.error('Error fetching song metadata:', error);
            setPopupData({ song: songTitle, artist: "Unknown", year: "Unknown" });
            setPopupVisible(true);
        }
    };

    const handleCountClick = (songTitle) => {
        const users = songToUsersMap[songTitle] || [];
        setUsersPopupData({ song: songTitle, users });
        setUsersPopupVisible(true);
    };

    const sortedFavorites = Object.entries(favoritesMap)
        .sort((a, b) => isReversed ? a[1] - b[1] : b[1] - a[1]);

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

            <div className="main-flex">
                <div className="left-panel">
                    <h1 className="title">Let's Get Lyrical!</h1>

                    <div className="table-view">
                        <h3>Friends List</h3>
                        <ul>
                            {friends.map((friend, index) => (
                                <li key={index}>{friend}</li>
                            ))}
                        </ul>
                    </div>

                    <div className="friends-form-container">
                        <form onSubmit={handleAddFriend}>
                            <FormField
                                label="Add Friend"
                                type="text"
                                id="friendusername"
                                value={friendUsername}
                                onChange={(e) => setFriendUsername(e.target.value)}
                            />
                            <button className="submit-btn" tabIndex={0} type="submit">Submit</button>
                        </form>
                    </div>
                </div>

                <div className="right-panel">
                    <h2>Compare with Friends</h2>

                    <div className="compare-form">
                        <input
                            type="text"
                            value={searchCompareName}
                            onChange={(e) => setSearchCompareName(e.target.value)}
                            placeholder="Search up friend to compare with"
                        />
                        <button tabIndex={0} onClick={handleSelectCompareFriend}>Select</button>
                    </div>

                    <div className="comparing-list">
                        <h4>Comparing with:</h4>
                        <p>{selectedFriends.join(", ")}</p>
                    </div>

                    {errorMessage && (
                        <div className="error-message">
                            {errorMessage}
                        </div>
                    )}

                    <button className="compare-btn" tabIndex={0} onClick={handleCompare} disabled={selectedFriends.length === 0}>
                        Compare
                    </button>

                    {Object.keys(favoritesMap).length > 0 && (
                        <>
                            <div className="favorites-list">
                                <h4>Combined Favorites:</h4>
                                <ul>
                                    {sortedFavorites.map(([song, count], index) => (
                                        <li key={index}>
                                  <span
                                      role="button"
                                      tabIndex={0}
                                      className="song-link"
                                      onClick={() => handleSongClick(song)}
                                      onKeyDown={e => {
                                          if (e.key === 'Enter') {
                                              e.preventDefault();
                                              handleSongClick(song);
                                          }
                                      }}
                                  >
                                    {song}:
                                  </span>{" "}
                                            <span
                                                role="button"
                                                tabIndex={0}
                                                className="song-count"
                                                onClick={() => handleCountClick(song)}
                                                onKeyDown={e => {
                                                    if (e.key === 'Enter') {
                                                        e.preventDefault();
                                                        handleCountClick(song);
                                                    }
                                                }}
                                                aria-label={`${count} users favorited ${song}`}
                                            >
                                            {count}
                                          </span>
                                        </li>
                                    ))}
                                </ul>


                            </div>

                            <button className="reverse-btn" tabIndex={0} onClick={handleReverseOrder}>
                                Reverse Order
                            </button>
                        </>
                    )}

                    {popupVisible && (
                        <div className="popup">
                            <div className="popup-content">
                                <h3>{popupData.song}</h3>
                                <p>Artist: {popupData.artist}</p>
                                <p>Year: {popupData.year}</p>
                                <button tabIndex={0} onClick={() => setPopupVisible(false)}>Close</button>
                            </div>
                        </div>
                    )}

                    {usersPopupVisible && (
                        <div className="popup">
                            <div className="popup-content">
                                <h3>{usersPopupData.song}</h3>
                                <p>Users who favorited:</p>
                                <ul>
                                    {usersPopupData.users.map((user, idx) => (
                                        <li key={idx}>{user}</li>
                                    ))}
                                </ul>
                                <button tabIndex={0} onClick={() => setUsersPopupVisible(false)}>Close</button>
                            </div>
                        </div>
                    )}
                </div>
            </div>
            <footer className="footer">
                <div className="team-text">Team 3</div>
            </footer>
        </>
    );
}

export default Friends;
