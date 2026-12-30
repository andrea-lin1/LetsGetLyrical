# Let's Get Lyrical

A web app that shows the words that come up most in the songs you listen to, and compares your taste with other people's.

Search for an artist, pick some songs, and get a word cloud built from their lyrics. Save favorites, rank them, and compare lists with friends.

## Features

- **Word clouds:** build one from an artist's top songs, hand-picked songs or your favorites. Switch to a table of word counts, or click a word to see which songs use it.
- **Favorites:** save songs, rank them with up and down controls, and set your list to public or private.
- **Friends:** add friends, combine your favorites with theirs, and see who favorited each song.
- **Soulmate and enemy:** find the public user whose frequent lyric words overlap yours the most or the least.
- **Accounts:** sign up and log in, with automatic logout after a minute of inactivity.

## Tech stack

| Layer | Tools |
|---|---|
| Frontend | React 18, React Router, wordcloud |
| Backend | Java 17, Spring Boot 3.2, Stanford CoreNLP (lemmatization) |
| Database | SQLite |
| External APIs | [Genius](https://docs.genius.com/) (artists and songs), [lyrics.ovh](https://lyrics.ovh/) (lyrics) |
| Testing | Jest, React Testing Library, JUnit, Mockito, Cucumber, Selenium |

## Running locally

You need JDK 17 or newer, Maven and a [Genius API access token](https://genius.com/api-clients). Maven downloads Node and builds the frontend for you.

1. Clone the repository.

   ```sh
   git clone https://github.com/andrea-lin1/LetsGetLyrical.git
   cd LetsGetLyrical
   ```

2. Set two environment variables.

   ```sh
   export GENIUS_ACCESS_TOKEN="Bearer <your token>"
   export ENCRYPTION_KEY="<exactly 16, 24 or 32 ASCII characters>"
   ```

3. Build and start the app.

   ```sh
   mvn compile
   mvn spring-boot:run
   ```

4. Open https://localhost:8080. The app uses a self-signed certificate for local development, so your browser will show a warning.

## Tests

```sh
mvn test                # JUnit and Jest, with coverage
mvn integration-test    # also runs the Cucumber acceptance tests
```

Coverage reports are written to `target/site/jacoco` (Java) and `site/coverage` (JavaScript).

## Project layout

```
site/src/pages/       React pages
site/src/hooks/       Inactivity logout
src/main/java/.../    controllers, services and encryption utilities
src/test/             JUnit tests and Cucumber step definitions
```

## Known limitations

- The database is cleared every time the server starts.
- Soulmate and enemy matching requests lyrics over HTTP while the server only accepts HTTPS, so word overlap is not computed correctly.
- Passwords are hashed with unsalted SHA-256. A production version should use bcrypt or Argon2.

## Background

Built as a group project for CSCI 310 (Software Engineering) at USC.

## My contributions

- Authentication
- Ranked favorites and privacy controls
- Compatibility matching
- Accessible React components
- Tests with Jest, JUnit and Cucumber
