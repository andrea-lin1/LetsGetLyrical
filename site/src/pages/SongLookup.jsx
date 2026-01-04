import React, { useEffect, useRef, useState } from 'react';
import WordCloud from 'wordcloud';
import '../styles/songlookup.css';

export const stopWords = new Set([
    'the', 'and', 'but', 'for', 'are', 'with', 'this', 'that', 'you', 'your',
    'have', 'was', 'were', 'will', 'what', 'when', 'where', 'who', 'whom',
    'why', 'how', 'all', 'any', 'can', 'did', 'do', 'does', 'had', 'has',
    'he', 'her', 'him', 'his', 'i', 'if', 'in', 'into', 'is', 'it', 'its',
    'me', 'my', 'no', 'not', 'of', 'on', 'or', 'our', 'she', 'so', 'than',
    'their', 'them', 'then', 'there', 'these', 'they', 'to', 'up', 'we',
    'which', 'would', 'a', 'an', 'at', 'be', 'by', 'from'
]);
export const slangWords = new Set([
    "wanna", "gonna", "gotta", "lemme", "gimme", "kinda", "outta", "lotta", "sorta"
]);
export const fetchSongReleaseDate = async (songId) => {
    try {
        const url = `/api/genius/songs/${songId}`;
        console.log(`Fetching: ${url}`);
        const response = await fetch(url);

        if (!response.ok) {
            console.error(`Error fetching song ${songId}:`, response.status, response.statusText);
            const errorText = await response.text();
            console.error(`🔍 Response body:`, errorText);
            return 'Unknown';
        }

        const data = await response.json();
        const releaseDate = data?.response?.song?.release_date;

        console.log(`Raw releaseDate for song ${songId}:`, releaseDate);

        if (!releaseDate) return 'Unknown';

        if (/^\d{4}-\d{2}-\d{2}$/.test(releaseDate)) {
            const year = releaseDate.split('-')[0];
            console.log('Extracted year:', parseInt(year));
            return year;
        }

        const yearMatch = releaseDate.match(/\b\d{4}\b/);
        if (yearMatch) {
            console.log('Extracted year:', parseInt(yearMatch[0]));
            return yearMatch[0];
        }

        return 'Unknown';
    } catch (error) {
        console.error(`Exception fetching song ${songId}:`, error);
        return 'Unknown';
    }
};

export const fetchLyrics = async (artist, title) => {
    try {
        const response = await fetch(`/api/lyrics?artist=${encodeURIComponent(artist)}&title=${encodeURIComponent(title)}`);
        const data = await response.json();
        return data.lyrics || '';
    } catch (error) {
        console.error(`Lyrics API error for "${title}" by ${artist}:`, error);
        return '';
    }
};

export const handleWordClick = async (
    word,
    addedSongs,
    artistName,
    fetchLyrics,
    setSelectedWord,
    setWordPerSong
) => {
    setSelectedWord(word)
    const matches = []

    for (const song of addedSongs) {
        const lyrics = await fetchLyrics(song.artist, song.title)
        const { cleanedPairs } = await cleanAndCountWords(lyrics, stopWords)
        const count = cleanedPairs.filter(p => p.lemma === word).length
        if (count > 0) {
            matches.push({
                title: song.title,
                artist: song.artist,
                year:  song.year,
                count
            })
        }
    }

    setWordPerSong(matches)
}

export const processSelectedSongs = async (songs, selectedSongs, artistName) => {
    const selected = songs.filter(song => selectedSongs.includes(song.id));

    return await Promise.all(
        selected.map(async (song) => {
            const year = await fetchSongReleaseDate(song.id);
            return {
                artist: song.primary_artist?.name || artistName,
                title: song.title,
                year
            };
        })
    );
};

export const countWordInText = (word, text) => {
    const regex = new RegExp(`\\b${word}\\b`, 'gi');
    return (text.match(regex) || []).length;
};

export const validateInput = (searchTerm, topLimit, setError, setShowErrorPopup) => {
    if (!searchTerm.trim()) {
        setError('Please enter an artist name.');
        setShowErrorPopup(true);
        return false;
    }

    if (!topLimit.trim() || isNaN(topLimit) || Number(topLimit) < 1) {
        setError('Please enter a valid number of songs (1 or more).');
        setShowErrorPopup(true);
        return false;
    }

    return true;
};

export const lemmatizeText = async (text) => {
    const res = await fetch("/api/lemmatize", {
        method: "POST",
        headers: { "Content-Type": "text/plain" },
        body: text
    });

    if (!res.ok) {
        console.error("Lemmatization API failed");
        return [];
    }

    return await res.json();
};

export const shouldLemmatize = (token) => {
    return !token.includes("'") && !slangWords.has(token.toLowerCase());
};

export const tokenizeLyrics = (text) => {
    return text.match(/\b[\w']+\b/g) || [];
};

export const cleanAndCountWords = async (text, stopWords) => {
    const importantSingleLetters = new Set(['i', 'a']);

    const tokens = tokenizeLyrics(text);
    const tokensToLemmatize = tokens.filter(shouldLemmatize);
    const contractions = tokens.filter(t => !shouldLemmatize(t));

    const rawPairs = tokensToLemmatize.length > 0
        ? await lemmatizeText(tokensToLemmatize.join(' '))
        : [];

    const contractionPairs = contractions.map(c => ({ word: c, lemma: c }));

    const combinedPairs = [...rawPairs, ...contractionPairs];

    const cleanedPairs = combinedPairs.map(({ word, lemma }) => {
        const cleanLemma = lemma.toLowerCase().replace(/[^\w']/g, '');
        const cleanWord = word.toLowerCase().replace(/[^\w']/g, '');
        return { word: cleanWord, lemma: cleanLemma };
    }).filter(({ word, lemma }) => {
        return (
            (word.length > 1 || importantSingleLetters.has(word)) &&
            (lemma.length > 1 || importantSingleLetters.has(lemma)) &&
            word !== "'" && lemma !== "'"
        );
    });

    const counts = {};
    cleanedPairs.forEach(({ lemma }) => {
        if (lemma && !stopWords.has(lemma)) {
            counts[lemma] = (counts[lemma] || 0) + 1;
        }
    });

    return { counts, cleanedPairs };
};

export const validateSelection = (selectedSongs, setError, setShowErrorPopup) => {
    if (selectedSongs.length === 0) {
        setError('Please select at least one song. ');
        setShowErrorPopup(true);
        return false;
    }
    return true;
};



export const handleSignOut = async (e) => {
    e.preventDefault();
    try {
        const response = await fetch('/api/user/signout', {
            method: 'POST',
            credentials: 'include'
        });

        if (response.ok) {
            window.location.href = 'https://localhost:8080/login';
        }
    } catch (error) {

    }
};


export const fetchArtistAndPerform = async ({
                                                searchTerm,
                                                setLoading,
                                                setError,
                                                setShowErrorPopup,
                                                setArtistId,
                                                setArtistName,
                                                setLastFetchedArtist,
                                                setArtistOptions,
                                                setPendingAction,
                                                setShowArtistPopup,
                                                topLimit,
                                                addedSongs,
                                                setSongs,
                                                setAddedSongs,
                                                loadSongs,
                                                completePendingAction
                                            }, actionType) => {
    setLoading(true);
    try {
        const response = await fetch(`/api/genius/search?q=${encodeURIComponent(searchTerm)}`);
        if (!response.ok) throw new Error('Search request failed');
        const data = await response.json();

        const hits = data.response.hits;
        const uniqueArtists = [];
        const artistIds = new Set();

        hits.forEach(hit => {
            const artist = hit.result?.primary_artist;
            if (artist && !artistIds.has(artist.id)) {
                artistIds.add(artist.id);
                uniqueArtists.push({
                    id: artist.id,
                    name: artist.name,
                    image_url: artist.image_url || ''
                });
            }
        });

        if (uniqueArtists.length === 0) {
            setError('No artist found with that name. ');
            setShowErrorPopup(true);
        } else if (uniqueArtists.length === 1) {
            const artist = uniqueArtists[0];
            setArtistId(artist.id);
            setArtistName(artist.name);
            setLastFetchedArtist(searchTerm.trim().toLowerCase());
            if (actionType === 'search') {
                await loadSongs(artist.id, 1);
            } else {
                setPendingAction({ type: actionType, artist });
                await completePendingAction(
                    actionType,
                    artist,
                    topLimit,
                    searchTerm,
                    fetchSongReleaseDate,
                    {
                        setArtistId,
                        setArtistName,
                        setLastFetchedArtist,
                        setSongs,
                        setAddedSongs,
                        loadSongs
                    }
                )
            }
        } else {
            setArtistOptions(uniqueArtists);
            setPendingAction({ type: actionType });
            setShowArtistPopup(true);
        }
    } catch (err) {
        setError('Error fetching artist: ' + err.message + ' ');
        setShowErrorPopup(true);
    } finally {
        setLoading(false);
    }
};

export async function completePendingAction(
    actionType,
    artist,
    topLimit,
    searchTerm,
    fetchSongReleaseDate,
    { setArtistId, setArtistName, setLastFetchedArtist, setSongs, setAddedSongs, loadSongs }
) {
    const res  = await fetch(
        `/api/genius/artist/${artist.id}/songs?per_page=${topLimit}&page=1`
    );
    const data = await res.json();
    const fetchedSongs = data.response.songs;

    setArtistId(artist.id);
    setArtistName(artist.name);
    setLastFetchedArtist(searchTerm.trim().toLowerCase());

    const formattedSongs = await Promise.all(
        fetchedSongs.map(async (s) => ({
            artist: s.primary_artist?.name,
            title:  s.title,
            year:   await fetchSongReleaseDate(s.id)
        }))
    );

    if (actionType === 'submit-top') {
        setSongs(fetchedSongs);
        setAddedSongs(formattedSongs);

    } else if (actionType === 'add-top') {
        setSongs(fetchedSongs);
        setAddedSongs(prev => {
            const newSongs = formattedSongs.filter(fs =>
                !prev.some(p => p.artist === fs.artist && p.title === fs.title)
            );
            return [...prev, ...newSongs];
        });

    } else {
        await loadSongs(artist.id, 1);
    }
}

export async function performArtistSelection(
    artist,
    {
        actionType,
        topLimit,
        searchTerm,
        fetchSongReleaseDate,
        completePendingAction,
        setShowArtistPopup,
        setPendingAction,
        setLastFetchedArtist,
        setArtistId,
        setArtistName,
        setSongs,
        setAddedSongs,
        loadSongs
    }
) {
    setShowArtistPopup(false);
    setPendingAction(prev => ({ ...prev, artist }));
    setLastFetchedArtist(searchTerm.trim().toLowerCase());

    await completePendingAction(
        actionType,
        artist,
        topLimit,
        searchTerm,
        fetchSongReleaseDate,
        {
            setArtistId,
            setArtistName,
            setLastFetchedArtist,
            setSongs,
            setAddedSongs,
            loadSongs
        }
    );
}

export async function highlightLyrics(
    match,
    selectedWord,
    fetchLyricsFn,
    setSelectedLyricsSong,
    setSelectedLyrics,
    setWordLemmaPairs
) {
    try {
        const lyrics = await fetchLyricsFn(match.artist, match.title)
        const { cleanedPairs } = await cleanAndCountWords(lyrics, stopWords)
        setWordLemmaPairs(cleanedPairs)
        const forms = Array.from(new Set(
            cleanedPairs
                .filter(p => p.lemma === selectedWord)
                .map(p => p.word)
        ))
        if (forms.length === 0) {
            setSelectedLyricsSong(match)
            setSelectedLyrics(lyrics)
            return
        }
        const pattern = forms
            .map(w => w.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'))
            .join('|')
        const regex = new RegExp(`\\b(${pattern})\\b`, 'gi')
        const highlighted = lyrics.replace(regex, '<mark>$1</mark>')
        setSelectedLyricsSong(match)
        setSelectedLyrics(highlighted)

    } catch (err) {
        console.error('Lyrics highlighting failed:', err)
    }
}


export async function handleAddFavorite(
    { song_title, artist, year },
    fetchFn = fetch,
    alertFn = alert,
    errorFn = console.error
) {
    try {
        const res = await fetchFn('/api/user/favorites', {
            method: 'POST',
            credentials: 'include',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ song_title, artist, year }),
        });
        const result = await res.json();

        if (res.status === 409) {
            alertFn(result.error || 'This song is already in your favorites.');
        } else if (res.ok) {
            alertFn(result.message || 'Added to favorites');
        } else {
            alertFn('Failed to add song to favorites.');
        }
    } catch (err) {
        alertFn('Error adding to favorites');
        errorFn(err);
    }
}

export function renderHighlightedLyrics(selectedLyrics, selectedWord, wordLemmaPairs) {
    const matched = new Set();

    if (selectedWord && Array.isArray(wordLemmaPairs)) {
        wordLemmaPairs.forEach(({ word, lemma }) => {
            if (lemma === selectedWord) matched.add(word);
        });
    }

    const sortedWords = Array.from(matched).sort((a, b) => b.length - a.length);
    let highlighted = selectedLyrics;

    sortedWords.forEach(w => {
        const re = new RegExp(`\\b(${w})\\b`, 'gi');
        highlighted = highlighted.replace(re, '<mark>$1</mark>');
    });

    return highlighted;
}





const SongLookup = () => {
    const [searchTerm, setSearchTerm] = useState('');
    const [topLimit, setTopLimit] = useState('');
    const [artistId, setArtistId] = useState(null);
    const [artistName, setArtistName] = useState('');
    const [songs, setSongs] = useState([]);
    const [selectedSongs, setSelectedSongs] = useState([]);
    const [addedSongs, setAddedSongs] = useState([]);
    const [currentPage, setCurrentPage] = useState(1);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [hasMore, setHasMore] = useState(false);
    const [artistOptions, setArtistOptions] = useState([]);
    const [showArtistPopup, setShowArtistPopup] = useState(false);
    const [showErrorPopup, setShowErrorPopup] = useState(false);
    const [pendingAction, setPendingAction] = useState(null);
    const [lastFetchedArtist, setLastFetchedArtist] = useState('');
    const [lyrics, setLyrics] = useState('');
    const [tableView, setTableView] = useState(false);
    const [wordFrequencies, setWordFrequencies] = useState([]);
    const [selectedWord, setSelectedWord] = useState(null);
    const [wordPerSong, setWordPerSong] = useState([]);
    const [rawWordCounts, setRawWordCounts] = useState({});
    const [selectedLyricsSong, setSelectedLyricsSong] = useState(null);
    const [selectedLyrics, setSelectedLyrics] = useState('');
    const [wordLemmaPairs, setWordLemmaPairs] = useState([]);

    useEffect(() => {
        if (addedSongs.length > 0) {
            console.log("Current Added Song Titles:", addedSongs.map(s => s.title));
        }
    }, [addedSongs]);

    useEffect(() => {
        const checkAuth = async () => {
            try {
                const response = await fetch('/api/user/check-auth', {
                    credentials: 'include'
                });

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

    const loadSongs = async (id, page) => {
        setLoading(true);
        try {
            const response = await fetch(`/api/genius/artist/${id}/songs?per_page=5&page=${page}`);
            if (!response.ok) throw new Error('Songs request failed');
            const data = await response.json();
            const newSongs = data.response.songs;

            setSongs(prev => page === 1 ? newSongs : [...prev, ...newSongs]);
            setHasMore(newSongs.length === 5);
            setCurrentPage(page);
        } catch (err) {
            setError('Error loading songs: ' + err.message + ' ');
            setShowErrorPopup(true);
        } finally {
            setLoading(false);
        }
    };

    const handleSearch = async (e) => {
        e.preventDefault();
        if (!searchTerm.trim()) {
            setError('Please enter an artist name. ');
            setShowErrorPopup(true);
            return;
        }

        setSongs([]);
        setSelectedSongs([]);
        setArtistId(null);
        setArtistName('');
        fetchArtistAndPerform({
            searchTerm,
            setLoading,
            setError,
            setShowErrorPopup,
            setArtistId,
            setArtistName,
            setLastFetchedArtist,
            setArtistOptions,
            setPendingAction,
            setShowArtistPopup,
            topLimit,
            addedSongs,
            setSongs,
            setAddedSongs,
            loadSongs,
            completePendingAction
        }, 'search');

    };

    const handleSelectArtist = artist => performArtistSelection(artist, {
        actionType: pendingAction?.type,
        topLimit,
        searchTerm,
        fetchSongReleaseDate,
        completePendingAction,
        setShowArtistPopup,
        setPendingAction,
        setLastFetchedArtist,
        setArtistId,
        setArtistName,
        setSongs,
        setAddedSongs,
        loadSongs
    });

    const handleSongClick = (id) => {
        setSelectedSongs(prev =>
            prev.includes(id)
                ? prev.filter(songId => songId !== id)
                : [...prev, id]
        );
    };

    const handleSubmitSelection = async () => {
        const isValid = validateInput(searchTerm, topLimit, setError, setShowErrorPopup);
        if (!isValid) return;

        if (!songs.length || searchTerm.trim().toLowerCase() !== lastFetchedArtist) {
            fetchArtistAndPerform({
                searchTerm,
                setLoading,
                setError,
                setShowErrorPopup,
                setArtistId,
                setArtistName,
                setLastFetchedArtist,
                setArtistOptions,
                setPendingAction,
                setShowArtistPopup,
                topLimit,
                addedSongs,
                setSongs,
                setAddedSongs,
                loadSongs,
                completePendingAction
            }, 'submit-top');

            return;
        }

        if (!validateSelection(selectedSongs, setError, setShowErrorPopup)) return;

        if (selectedSongs.length > Number(topLimit)) {
            setError(`You can select at most ${topLimit} songs. `);
            setShowErrorPopup(true);
            return;
        }

        const formatted = await processSelectedSongs(songs, selectedSongs, artistName);
        setAddedSongs(formatted);
    };


    const handleAddToResult = async () => {
        if (addedSongs.length === 0) {
            setError('The word cloud is empty. ');
            setShowErrorPopup(true);
            return;
        }

        const isValid = validateInput(searchTerm, topLimit, setError, setShowErrorPopup);
        if (!isValid) return;

        if (!songs.length || searchTerm.trim().toLowerCase() !== lastFetchedArtist) {
            fetchArtistAndPerform({
                searchTerm,
                setLoading,
                setError,
                setShowErrorPopup,
                setArtistId,
                setArtistName,
                setLastFetchedArtist,
                setArtistOptions,
                setPendingAction,
                setShowArtistPopup,
                topLimit,
                addedSongs,
                setSongs,
                setAddedSongs,
                loadSongs,
                completePendingAction
            }, 'add-top');

            return;
        }

        if (!validateSelection(selectedSongs, setError, setShowErrorPopup)) return;

        if (selectedSongs.length > Number(topLimit)) {
            setError(`You can select at most ${topLimit} songs.`);
            setShowErrorPopup(true);
            return;
        }

        const formatted = await processSelectedSongs(songs, selectedSongs, artistName);
        const newSongs = formatted.filter(song =>
            !addedSongs.some(s =>
                s.artist === song.artist && s.title === song.title
            )
        );

        setAddedSongs(prev => [...prev, ...newSongs]);
    };

    const addFavoritesToWordCloud = async () => {
        try {

            const response = await fetch(`/api/user/favorites`, {
                method: 'GET',
                credentials: 'include'
            });

            if (response.ok) {
                const favoriteSongs = await response.json();
                console.log("Fetched favorite songs:", favoriteSongs);


                const validFavoriteSongs = favoriteSongs.filter(song => song.song_title && song.artist);
                console.log("Valid favorite songs:", validFavoriteSongs);

                if (validFavoriteSongs.length === 0) {
                    console.warn("No valid favorite songs to add.");
                    return;
                }

                setAddedSongs(prevAddedSongs => {
                    const prevSet = new Set(prevAddedSongs.map(song => `${song.title}||${song.artist}`));

                    const newSongs = validFavoriteSongs
                        .filter(favoriteSong =>
                            !prevSet.has(`${favoriteSong.song_title}||${favoriteSong.artist}`)
                        )
                        .map(favoriteSong => ({
                            title: favoriteSong.song_title,
                            artist: favoriteSong.artist,
                            year: favoriteSong.year
                        }));

                    console.log("New songs to be added:", newSongs);

                    return [...prevAddedSongs, ...newSongs];
                });

                console.log('Favorite songs successfully added to the word cloud.');
            } else {
                console.error("Failed to fetch favorite songs from server.");
            }
        } catch (error) {
            console.error("Error adding favorites to word cloud:", error);
        }
    };

    const createCloudFromFavorites = async () => {
        try {
            const response = await fetch(`/api/user/favorites`, {
                method: 'GET',
                credentials: 'include'
            });

            if (!response.ok) {
                console.error("Failed to fetch favorite songs.");
                return;
            }

            const favoriteSongs = await response.json();
            console.log("Fetched favorite songs for new cloud:", favoriteSongs);

            const validFavoriteSongs = favoriteSongs
                .filter(song => song.song_title && song.artist)
                .map(song => ({
                    title: song.song_title,
                    artist: song.artist,
                    year: song.year
                }));

            if (validFavoriteSongs.length === 0) {
                console.warn("No valid favorite songs to create cloud.");
                setAddedSongs([]);
                return;
            }


            setAddedSongs(validFavoriteSongs);

            console.log('Created cloud from favorites!');
        } catch (error) {
            console.error("Error creating cloud from favorites:", error);
        }
    };

    const canvasRef = useRef(null);

    useEffect(() => {
        if (!canvasRef.current || addedSongs.length === 0 || tableView) return;

        const fetchLyricsAndBuildWordCloud = async () => {
            const canvas = canvasRef.current;


            const parent = canvas.parentElement;

            const ctx = canvas.getContext('2d');
            ctx.clearRect(0, 0, canvas.width, canvas.height);

            let fullLyrics = '';
            for (const song of addedSongs) {
                console.log(`Fetching lyrics for: ${song.title} by ${song.artist}`);
                const lyricsText = await fetchLyrics(song.artist, song.title);
                if (!lyricsText) {
                    console.warn(`No lyrics found for "${song.title}"`);
                }
                fullLyrics += ' ' + lyricsText;
            }

            console.log("Combined lyrics:", fullLyrics.slice(0, 300), '...');

            const { counts, cleanedPairs } = await cleanAndCountWords(fullLyrics, stopWords);
            setRawWordCounts(counts);

            const wordList = Object.entries(counts)
                .sort((a, b) => b[1] - a[1])
                .slice(0, 100);

            console.log("Word list (top 5):", wordList.slice(0, 5));
            console.log("Canvas size:", canvas.width, canvas.height);

            setWordFrequencies(wordList);

            if (wordList.length === 0) {
                console.warn("Word list is empty, skipping word cloud rendering.");
                return;
            }

            WordCloud(canvas, {
                list: wordList,
                gridSize: 4,
                weightFactor: (w) => {
                    const base = wordList.length < 20 ? 30 : 15;
                    return Math.pow(w, 1.2) * base;
                },
                fontFamily: 'sans-serif',
                color: () => {
                    const palette = [
                        "#012A4A", "#013A63", "#01497C", "#014F86", "#2A6F97",
                        "#2C7DA0", "#468FAF", "#61A5C2", "#89C2D9", "#A9D6E5"
                    ];
                    return palette[Math.floor(Math.random() * palette.length)];
                },
                backgroundColor: '#ffffff',
                rotateRatio: 0.2,
                drawOutOfBound: false,
                shrinkToFit: true,
                click: (item) => {
                    handleWordClick(
                        item[0],
                        addedSongs,
                        artistName,
                        fetchLyrics,
                        setSelectedWord,
                        setWordPerSong
                    );
                },
                shape: 'ellipse'
            });
        };

        fetchLyricsAndBuildWordCloud();
    }, [addedSongs, tableView]);


    useEffect(() => {
        const loadLyrics = async () => {
            const lyricsArray = await Promise.all(
                addedSongs.map(song =>
                    fetchLyrics(song.artist, song.title)
                )
            );


            const allLyrics = lyricsArray.join('\n');


            console.log("Combined Lyrics:", allLyrics);

        };

        if (addedSongs.length > 0) {
            loadLyrics();
        }
    }, [addedSongs]);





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
                {/* LEFT SIDE: Word Cloud + Word Occurrences */}
                <div className="left-panel">
                    <h1 className="title">Let's Get Lyrical!</h1>
                    <div className="wordcloud-controls">
                        <button
                            type="button"
                            className="toggle-view-btn"
                            tabIndex={0}
                            aria-pressed={tableView}
                            onClick={() => {
                                setTableView(v => !v);
                                setSelectedWord(null);
                                setWordPerSong([]);
                            }}
                            onKeyDown={e => {
                                if (e.key === 'Enter') {
                                    e.preventDefault();
                                    setTableView(v => !v);
                                    setSelectedWord(null);
                                    setWordPerSong([]);
                                }
                            }}
                        >
                            {tableView
                                ? 'Change To Word Cloud View'
                                : 'Change To Table View'}
                        </button>
                    </div>

                    {tableView ? (
                        <div className="table-view">
                            <h3>Word Frequencies</h3>
                            <ul>
                                {wordFrequencies.map(([word], idx) => (
                                    <li
                                        key={idx}
                                        role="button"
                                        tabIndex={0}
                                        aria-pressed={selectedWord === word}
                                        className={`word-item ${selectedWord === word ? 'selected' : ''}`}
                                        onClick={() =>
                                            handleWordClick(
                                                word,
                                                addedSongs,
                                                artistName,
                                                fetchLyrics,
                                                setSelectedWord,
                                                setWordPerSong
                                            )
                                        }
                                        onKeyDown={e => {
                                            if (e.key === 'Enter') {
                                                e.preventDefault();
                                                handleWordClick(
                                                    word,
                                                    addedSongs,
                                                    artistName,
                                                    fetchLyrics,
                                                    setSelectedWord,
                                                    setWordPerSong
                                                );
                                            }
                                        }}
                                    >
                                        {word}: {rawWordCounts[word]}
                                    </li>
                                ))}
                            </ul>
                        </div>
                    ) : (
                        <div className="wordcloud-section">
                            <canvas ref={canvasRef} width={800} height={600}></canvas>
                        </div>
                    )}

                    {selectedWord && (
                        <div className="word-details">
                            <p data-testid="selected-word-label">
                                Selected word: <strong>{selectedWord}</strong>
                            </p>
                            <ul className="word-occurrence-list">
                                {wordPerSong.map((match, i) => (
                                    <li key={i} tabIndex={0} className="word-detail-row hover-container">
                                  <span
                                      role="button"
                                      tabIndex={0}
                                      data-testid={`word-occurrence-${match.title.replace(/\s+/g, '-')}`}
                                      className="song-title-hover-target"
                                      style={{cursor: 'pointer', textDecoration: 'underline'}}
                                      onClick={() =>
                                          highlightLyrics(
                                              match,
                                              selectedWord,
                                              fetchLyrics,
                                              setSelectedLyricsSong,
                                              setSelectedLyrics,
                                              setWordLemmaPairs
                                          )
                                      }
                                      onKeyDown={e => {
                                          if (e.key === 'Enter') {
                                              e.preventDefault();
                                              highlightLyrics(
                                                  match,
                                                  selectedWord,
                                                  fetchLyrics,
                                                  setSelectedLyricsSong,
                                                  setSelectedLyrics,
                                                  setWordLemmaPairs
                                              )
                                          }
                                      }}

                                  >
                                    {match.title} by {match.artist} — {match.count} time(s)
                                  </span>
                                        <button
                                            className="add-favorite-btn"
                                            tabIndex={0}
                                            onClick={() =>
                                                handleAddFavorite(
                                                    {song_title: match.title, artist: match.artist, year: match.year}
                                                )
                                            }

                                        >
                                            Add to Favorites
                                        </button>
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}
                </div>

                {/* RIGHT SIDE: Song Lookup Form */}
                <div className="lookup-section">
                    <form onSubmit={handleSearch} className="songlookup-form-grid">
                        <div className="form-row">
                            <label htmlFor="artist-input">Artist:</label>
                            <input
                                id="artist-input"
                                type="text"
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                            />
                        </div>
                        <div className="form-row">
                            <label htmlFor="top-songs-input"># of top songs:</label>
                            <input
                                id="top-songs-input"
                                type="text"
                                value={topLimit}
                                onChange={(e) => setTopLimit(e.target.value)}
                            />
                        </div>
                        <div className="form-row full-width">
                            <button type="submit">Search</button>
                        </div>
                    </form>

                    {artistName && <h3>Songs by {artistName}</h3>}

                    {songs.length > 0 && (
                        <div className="song-results">
                            {songs.map(song => (
                                <div key={song.id} className="song-item with-checkbox">
                                    <div
                                        role="checkbox"
                                        aria-checked={selectedSongs.includes(song.id)}
                                        tabIndex={0}
                                        className={`checkbox ${selectedSongs.includes(song.id) ? 'checked' : ''}`}
                                        onClick={() => handleSongClick(song.id)}
                                        onKeyDown={e => {
                                            if (e.key === 'Enter') {
                                                e.preventDefault();
                                                handleSongClick(song.id);
                                            }
                                        }}
                                    >
                                        {selectedSongs.includes(song.id) && <span className="checkmark">✓</span>}
                                    </div>
                                    <div className="song-content">
                                        <h4>{song.title}</h4>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}

                    {hasMore && (
                        <button
                            onClick={() => loadSongs(artistId, currentPage + 1)}
                            tabIndex={0}
                        >
                            Load More Songs
                        </button>
                    )}

                    <div className="button-row">
                        <button
                            type="button"
                            onClick={handleSubmitSelection}
                            className="modal-btn"
                            tabIndex={0}
                        >
                            Submit
                        </button>
                        <button
                            type="button"
                            onClick={handleAddToResult}
                            className="modal-btn"
                            tabIndex={0}
                        >
                            Add to Result
                        </button>
                    </div>

                    <div className="button-row2">
                        <button
                            type="button"
                            onClick={createCloudFromFavorites}
                            className="modal-btn"
                            tabIndex={0}
                        >
                            Create Cloud from Favorites
                        </button>
                        <button
                            type="button"
                            onClick={addFavoritesToWordCloud}
                            className="modal-btn"
                            tabIndex={0}
                        >
                        Add Favorites to Cloud
                        </button>
                    </div>

                </div>
                {selectedLyricsSong && (
                    <div className="modal-backdrop" data-testid="lyrics-modal">
                        <div className="modal" style={{maxHeight: '70vh', overflowY: 'auto'}}>
                            <h3>{selectedLyricsSong.title}</h3>
                            <p><strong>Artist:</strong> {selectedLyricsSong.artist}</p>
                            <p><strong>Year:</strong> {selectedLyricsSong.year || 'Unknown'}</p>
                            <pre
                                dangerouslySetInnerHTML={{
                                    __html: renderHighlightedLyrics(
                                        selectedLyrics,
                                        selectedWord,
                                        wordLemmaPairs
                                    )
                                }}
                            />

                            <button onClick={() => setSelectedLyricsSong(null)} tabIndex={0} className="modal-btn">Close</button>
                        </div>
                    </div>
                )}
                {/* ARTIST SELECT POPUP */}
                {showArtistPopup && (
                    <div className="modal-backdrop">
                        <div className="modal">
                            <h4>Select the correct artist:</h4>
                            {artistOptions.map(artist => (
                                <div
                                    key={artist.id}
                                    role="button"
                                    tabIndex={0}
                                    className="artist-option"
                                    onClick={() => handleSelectArtist(artist)}
                                    onKeyDown={e => {
                                        if (e.key === 'Enter') {
                                            e.preventDefault();
                                            handleSelectArtist(artist);
                                        }
                                    }}
                                >
                                    <img
                                        src={artist.image_url}
                                        alt={`Profile picture of ${artist.name}`}
                                        className="artist-image"
                                    />
                                    <span>{artist.name}</span>
                                </div>
                            ))}
                            <button onClick={() => setShowArtistPopup(false)} className="modal-btn">
                                Cancel
                            </button>
                        </div>
                    </div>
                )}
                {showErrorPopup && (
                    <div className="modal-backdrop" data-testid="error-popup">
                        <div className="modal">
                            <p>{error}</p>
                            <button onClick={() => setShowErrorPopup(false)} tabIndex={0} className="modal-btn">OK</button>
                        </div>
                    </div>
                )}
            </div>
            <div className="team-text">Team 3</div>
        </>
    );

};

export default SongLookup;