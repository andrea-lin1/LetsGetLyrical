import React from "react";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { BrowserRouter } from "react-router-dom";
import Friends from "./Friends";
import { within } from "@testing-library/react";

global.fetch = jest.fn();

afterEach(() => {
    jest.clearAllMocks();
    window.history.pushState(null, document.title, "/");
});

test("renders Friends component and fetches friends", async () => {
    fetch.mockResolvedValueOnce({
        ok: true,
        json: async () => ["Alice", "Bob"],
    });

    render(<Friends />, { wrapper: BrowserRouter });

    expect(await screen.findByText("Friends List")).toBeInTheDocument();
    expect(await screen.findByText("Alice")).toBeInTheDocument();
    expect(await screen.findByText("Bob")).toBeInTheDocument();
});

test("handles error while fetching friends", async () => {
    console.error = jest.fn();
    fetch.mockRejectedValueOnce(new Error("Fetch failed"));

    render(<Friends />, { wrapper: BrowserRouter });

    await waitFor(() => {
        expect(console.error).toHaveBeenCalledWith(
            "Error fetching friends:",
            expect.any(Error)
        );
    });
});

test("handles error while adding a friend", async () => {
    console.error = jest.fn();
    fetch
        .mockResolvedValueOnce({
            ok: true,
            json: async () => [],
        })
        .mockRejectedValueOnce(new Error("Add failed"));

    render(<Friends />, { wrapper: BrowserRouter });

    const user = userEvent.setup();
    const friendField = await screen.findByLabelText(/Add Friend/i);
    await user.type(friendField, "Bob");
    await user.click(screen.getByRole('button', { name: /Submit/i }));

    await waitFor(() => {
        expect(console.error).toHaveBeenCalledWith(
            "Error adding friend:",
            expect.any(Error)
        );
    });
});

// helper function to render with BrowserRouter
const renderFriends = () => render(<Friends />, { wrapper: BrowserRouter });

test("shows error if search is empty", async () => {
    fetch.mockResolvedValueOnce({ ok: true, json: async () => [] });

    renderFriends();
    const user = userEvent.setup();

    await user.click(screen.getByRole('button', { name: /Select/i }));
    expect(await screen.findByText("Please enter a friend's username.")).toBeInTheDocument();
});

test("shows error if user not in friends list", async () => {
    fetch.mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] });

    renderFriends();
    const user = userEvent.setup();

    const input = await screen.findByPlaceholderText(/Search up friend/i);
    await user.type(input, "Bob");
    await user.click(screen.getByRole('button', { name: /Select/i }));

    expect(await screen.findByText("User not in your friends list.")).toBeInTheDocument();
});

test("does nothing if user already selected", async () => {
    fetch.mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] });

    renderFriends();
    const user = userEvent.setup();

    const input = await screen.findByPlaceholderText(/Search up friend/i);
    await user.type(input, "Alice");

    // Mock successful privacy check
    fetch.mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) });
    await user.click(screen.getByRole('button', { name: /Select/i }));

    await waitFor(() => {
        expect(screen.queryByText("User not in your friends list.")).not.toBeInTheDocument();
    });

    // Try selecting Alice again
    await user.type(input, "Alice");
    await user.click(screen.getByRole('button', { name: /Select/i }));

    expect(screen.queryByText("User not in your friends list.")).not.toBeInTheDocument();
});

test("shows error if user's favorites are private", async () => {
    fetch.mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] });

    renderFriends();
    const user = userEvent.setup();

    const input = await screen.findByPlaceholderText(/Search up friend/i);
    await user.type(input, "Alice");

    fetch.mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: true }) });
    await user.click(screen.getByRole('button', { name: /Select/i }));

    expect(await screen.findByText("This user's favorites are private.")).toBeInTheDocument();
});

test("authentication check redirects to login when not authenticated", async () => {
    // Mock fetch to return a non-ok response for authentication check
    fetch.mockImplementationOnce((url) => {
        return Promise.resolve({
            ok: false
        });
    });

    // Mock window.location.href
    const originalLocation = window.location;
    delete window.location;
    window.location = { href: '' };

    render(<Friends />, {wrapper: BrowserRouter});

    // Wait for the authentication check to complete
    await waitFor(() => {
        expect(window.location.href).toBe('https://localhost:8080/login');
    });

    // Restore original location
    window.location = originalLocation;
});

test("authentication check handles network error", async () => {
    // Mock fetch to throw a network error
    fetch.mockImplementationOnce(() => {
        return Promise.reject(new Error('Network error'));
    });

    // Mock console.error to prevent error logging in test output
    const consoleErrorSpy = jest.spyOn(console, 'error').mockImplementation(() => {});

    // Mock window.location.href
    const originalLocation = window.location;
    delete window.location;
    window.location = { href: '' };

    render(<Friends />, {wrapper: BrowserRouter});

    // Wait for the authentication check to complete
    await waitFor(() => {
        expect(window.location.href).toBe('https://localhost:8080/login');
    });

    // Restore original location and console.error
    window.location = originalLocation;
    consoleErrorSpy.mockRestore();
});

test("sign out successful", async () => {
    // Mock fetch to return a successful sign-out response
    fetch.mockImplementationOnce((url) => {
        return Promise.resolve({
            ok: true
        });
    });

    // Mock fixed the testingwindow.location.href
    const originalLocation = window.location;
    delete window.location;
    window.location = { href: '' };

    const user = userEvent.setup();
    render(<Friends />, {wrapper: BrowserRouter});

    // Find and click the sign-out button
    const signOutButton = screen.getByRole('link', { name: /Sign Out/i });
    await user.click(signOutButton);

    // Wait for redirection to login page
    await waitFor(() => {
        expect(window.location.href).toBe('https://localhost:8080/login');
    });

    // Restore original location
    window.location = originalLocation;
});

test("redirects to login when check-auth returns non-ok", async () => {
    const origLocation = window.location;
    delete window.location;
    window.location = { href: "" };

    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => [] })        // fetchFriends
        .mockResolvedValueOnce({ ok: false });

    render(<Friends />, { wrapper: BrowserRouter });

    await waitFor(() => {
        expect(window.location.href).toBe("https://localhost:8080/login");
    });

    window.location = origLocation;
});

test("does not redirect when check-auth returns ok", async () => {
    const originalLocation = window.location
    delete window.location
    window.location = { href: "" }

    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => [] })
        .mockResolvedValueOnce({ ok: true })

    render(<Friends />, { wrapper: BrowserRouter })

    await waitFor(() => {
        expect(fetch).toHaveBeenCalledWith("/api/user/check-auth", { credentials: "include" })
    })

    expect(window.location.href).toBe("")

    window.location = originalLocation
})

test("sign out redirects when signout returns ok", async () => {
    const originalLocation = window.location
    delete window.location
    window.location = { href: "" }

    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => [] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true })

    const user = userEvent.setup()
    render(<Friends />, { wrapper: BrowserRouter })
    await user.click(screen.getByText("Sign Out"))

    await waitFor(() => {
        expect(window.location.href).toBe("https://localhost:8080/login")
    })

    window.location = originalLocation
})

test("sign out does nothing when signout returns not ok", async () => {
    const originalLocation = window.location
    delete window.location
    window.location = { href: "" }

    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => [] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: false })

    const user = userEvent.setup()
    render(<Friends />, { wrapper: BrowserRouter })
    await user.click(screen.getByText("Sign Out"))

    await waitFor(() => {
        expect(window.location.href).toBe("")
    })

    window.location = originalLocation
})

test("handleAddFriend calls fetchFriends and clears input on success", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => [] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ["Bob"] })

    render(<Friends />, { wrapper: BrowserRouter })
    const user = userEvent.setup()
    const friendField = await screen.findByLabelText(/Add Friend/i)
    await user.type(friendField, "Bob")
    await user.click(screen.getByRole("button", { name: /Submit/i }))
    expect(await screen.findByText("Bob")).toBeInTheDocument()
    expect(friendField.value).toBe("")
})

test("shows server error when privacy check fetch fails", async () => {
    const consoleErrorSpy = jest.spyOn(console, "error").mockImplementation(() => {})
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockRejectedValueOnce(new Error("Network failure"))

    renderFriends()
    const user = userEvent.setup()
    const input = await screen.findByPlaceholderText(/Search up friend/i)
    await user.type(input, "Alice")
    await user.click(screen.getByRole("button", { name: /Select/i }))

    expect(await screen.findByText("Server error. Please try again.")).toBeInTheDocument()
    expect(consoleErrorSpy).toHaveBeenCalledWith("Error checking privacy:", expect.any(Error))
    consoleErrorSpy.mockRestore()
})

test("handleCompare logs error on exception", async () => {
    const consoleErrorSpy = jest.spyOn(console, "error").mockImplementation(() => {})
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockRejectedValueOnce(new Error("Boom"))

    renderFriends()
    const user = userEvent.setup()
    const input = await screen.findByPlaceholderText(/Search up friend/i)
    await user.type(input, "Alice")
    await user.click(screen.getByRole("button", { name: /Select/i }))
    await user.click(screen.getByRole("button", { name: /Compare/i }))
    expect(consoleErrorSpy).toHaveBeenCalledWith("Error during comparison:", expect.any(Error))
    expect(screen.queryByText("Combined Favorites:")).toBeNull()
    consoleErrorSpy.mockRestore()
})

test("handleCompare logs and skips when current username fetch fails", async () => {
    const consoleErrorSpy = jest.spyOn(console, "error").mockImplementation(() => {})
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: false, json: async () => ({}) })

    renderFriends()
    const user = userEvent.setup()
    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice")
    await user.click(screen.getByRole("button", { name: /Select/i }))
    await user.click(screen.getByRole("button", { name: /Compare/i }))

    await waitFor(() => {
        expect(consoleErrorSpy).toHaveBeenCalledWith("Failed to fetch current username")
    })
    expect(screen.queryByText("Combined Favorites:")).toBeNull()
    consoleErrorSpy.mockRestore()
})

test("handleCompare merges duplicate current user favorites into existing entry", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["SongA", "SongA"] })
        .mockResolvedValueOnce({ ok: true, json: async () => [] });

    renderFriends();
    await screen.findByText("Alice");
    const user = userEvent.setup();
    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    const header = await screen.findByText("Combined Favorites:");
    const items = header.parentElement.querySelectorAll("li");

    expect(items).toHaveLength(1);
    expect(items[0].textContent).toContain("SongA");
    expect(items[0].textContent).toContain("2");
});

test("handleCountClick opens users popup scoped to clicked song", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["Song1", "Song2"] })
        .mockResolvedValueOnce({ ok: true, json: async () => ["Song1"] });

    renderFriends();
    await screen.findByText("Alice");
    const user = userEvent.setup();
    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));
    await screen.findByText("Combined Favorites:");
    const countSpans = screen.getAllByText("2");
    await user.click(countSpans[0]);
    const popup = screen.getByText("Users who favorited:").parentElement;
    const users = Array.from(popup.querySelectorAll("li")).map(li => li.textContent);
    expect(users).toEqual(["Me","Alice"]);
});

test("handleCompare initializes songToUsers for friend-only songs", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })        // fetchFriends
        .mockResolvedValueOnce({ ok: true })                                     // checkAuth
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) }) // privacy
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) }) // current-username
        .mockResolvedValueOnce({ ok: true, json: async () => [] })               // current user favorites
        .mockResolvedValueOnce({ ok: true, json: async () => ["FriendSong"] });  // friend favorites

    renderFriends();
    await screen.findByText("Alice");
    const user = userEvent.setup();
    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));

    const compareContainer = screen.getByText("Comparing with:").parentElement;
    await waitFor(() =>
        expect(compareContainer.querySelector("p").textContent).toBe("Alice")
    );

    const compareButton = screen.getByRole("button", { name: /Compare/i });
    await waitFor(() => expect(compareButton).toBeEnabled());
    await user.click(compareButton);

    const header = await screen.findByText("Combined Favorites:");
    const items = header.parentElement.querySelectorAll("li");
    expect(items).toHaveLength(1);
    expect(items[0].textContent).toContain("FriendSong");
    expect(items[0].textContent).toContain("1");
});

// … your imports and setup remain unchanged …

test("handleCompare includes only current user favorites when friend fetch fails", async () => {
    const consoleErrorSpy = jest.spyOn(console, "error").mockImplementation(() => {});
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["Song1", "Song2"] })
        .mockRejectedValueOnce(new Error("Friend fetch failed"));

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    expect(consoleErrorSpy).toHaveBeenCalledWith("Error fetching favorites for Alice:", expect.any(Error));

    // Now just look for “Song1” and “Song2” anywhere in the text
    expect(await screen.findByText(/Song1/)).toBeInTheDocument();
    expect(screen.getByText(/Song2/)).toBeInTheDocument();
    expect(screen.queryByText(/Song3/)).toBeNull();

    consoleErrorSpy.mockRestore();
});

test("handleCompare reuses existing songToUsers entry when song repeats", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["SongX"] })
        .mockResolvedValueOnce({ ok: true, json: async () => ["SongX"] });

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    // Loose match on “SongX”
    expect(await screen.findByText(/SongX/)).toBeInTheDocument();
    // And now look for the count “2”
    expect(screen.getByText(/^2$/)).toBeInTheDocument();
});

test("handleSongClick success shows metadata modal", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["SongX"] })
        .mockResolvedValueOnce({ ok: true, json: async () => [] })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ artist: "ArtistX", year: "2000" }) });

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    // Find the list item by substring
    const songItem = await screen.findByText(/SongX/);
    await user.click(songItem);

    // Then assert the modal contents
    expect(await screen.findByText("Artist: ArtistX")).toBeInTheDocument();
    expect(screen.getByText("Year: 2000")).toBeInTheDocument();
});

test("handleSongClick failure shows Unknown metadata", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["SongX"] })
        .mockResolvedValueOnce({ ok: true, json: async () => [] })
        .mockResolvedValueOnce({ ok: false });

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend to compare with/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    const songItem = await screen.findByText(/SongX/);
    await user.click(songItem);

    expect(await screen.findByText("Artist: Unknown")).toBeInTheDocument();
    expect(screen.getByText("Year: Unknown")).toBeInTheDocument();
});

test("handleSongClick triggers on Enter key", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })               // fetchFriends
        .mockResolvedValueOnce({ ok: true })                                            // checkAuth
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })  // privacy check
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })    // current username
        .mockResolvedValueOnce({ ok: true, json: async () => ["Song1"] })               // current user favorites
        .mockResolvedValueOnce({ ok: true, json: async () => [] })                      // friend favorites
        .mockResolvedValueOnce({ ok: true, json: async () => ({ artist: "Artist1", year: "1999" }) }); // metadata

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    const songButton = await screen.findByRole("button", { name: /^Song1:$/ });
    songButton.focus();
    await user.keyboard('{Enter}');

    expect(await screen.findByText("Artist: Artist1")).toBeInTheDocument();
    expect(screen.getByText("Year: 1999")).toBeInTheDocument();
});

test("handleCountClick triggers on Enter key", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })
        .mockResolvedValueOnce({ ok: true }) // check-auth
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })
        .mockResolvedValueOnce({ ok: true, json: async () => ["Song1"] })
        .mockResolvedValueOnce({ ok: true, json: async () => ["Song1"] });

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    const countButton = await screen.findByRole("button", { name: /2 users favorited Song1/i });
    countButton.focus();
    await user.keyboard("{Enter}");

    const popup = await screen.findByText("Users who favorited:");
    const popupContainer = popup.closest(".popup");
    expect(within(popupContainer).getByText("Me")).toBeInTheDocument();
    expect(within(popupContainer).getByText("Alice")).toBeInTheDocument();
});


test("handleReverseOrder toggles sort order", async () => {
    fetch
        .mockResolvedValueOnce({ ok: true, json: async () => ["Alice"] })              // fetchFriends
        .mockResolvedValueOnce({ ok: true })                                           // checkAuth
        .mockResolvedValueOnce({ ok: true, json: async () => ({ isPrivate: false }) })// privacy
        .mockResolvedValueOnce({ ok: true, json: async () => ({ username: "Me" }) })  // current username
        .mockResolvedValueOnce({ ok: true, json: async () => ["A", "B"] })            // Me's favorites
        .mockResolvedValueOnce({ ok: true, json: async () => ["A"] });                // Alice's favorites

    renderFriends();
    const user = userEvent.setup();

    await user.type(screen.getByPlaceholderText(/Search up friend/i), "Alice");
    await user.click(screen.getByRole("button", { name: /Select/i }));
    await user.click(screen.getByRole("button", { name: /Compare/i }));

    // Scope to the "Combined Favorites" container
    const favoritesSection = await screen.findByText("Combined Favorites:");
    const favoritesList = favoritesSection.closest("div")?.querySelector("ul");
    const before = within(favoritesList).getAllByRole("listitem").map(li => li.textContent);

    expect(before[0]).toContain("A");
    expect(before[0]).toMatch(/2/); // match "2" somewhere
    expect(before[1]).toContain("B");
    expect(before[1]).toMatch(/1/);

    // Click "Reverse Order"
    await user.click(screen.getByRole("button", { name: /Reverse Order/i }));

    const after = within(favoritesList).getAllByRole("listitem").map(li => li.textContent);
    expect(after[0]).toContain("B");
    expect(after[1]).toContain("A");
});
