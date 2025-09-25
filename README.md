Shazam Clone in Java 🎤🎵
This project is a Java implementation of a music identification algorithm, inspired by the concepts behind Shazam. It can analyze a short audio clip recorded from a microphone, create a unique "fingerprint" of it, and match it against a pre-indexed database of your own music files.

This implementation is based on the principles described in the blog post about creating a Shazam-like algorithm, focusing on spectrogram analysis and time-offset matching.

Features
🎵 Index Local Music: Scans a directory of your .mp3 files and creates a fingerprint database.

🎤 Identify from Microphone: Listens to your microphone for a few seconds to identify a playing song.

⚙️ Spectrogram Analysis: Uses the Fast Fourier Transform (FFT) to convert audio into the frequency domain.

🔑 Robust Hashing: Creates unique hashes based on peak frequencies in the audio signal.

🚀 Fast Matching: Uses a hash map for efficient lookups and a time-offset method to find the correct song.

How It Works
The algorithm follows these main steps:

Audio Input: The application can read audio from .mp3 files (for indexing) or directly from the microphone (for matching). All audio is converted into a standard mono format (44100Hz, 16-bit).

Chunking & FFT: The audio signal (time-domain) is broken down into small, overlapping chunks. Each chunk is then processed with a Fast Fourier Transform (FFT), which converts it into the frequency domain. This reveals which frequencies are present in that small slice of time. The result is essentially a spectrogram.

Fingerprinting & Hashing: For each time slice (chunk), the algorithm identifies the frequencies with the highest energy (magnitude) across several predefined frequency ranges (e.g., low bass, mid-range, etc.). These key frequency points form a unique "fingerprint" for that moment in the song. This fingerprint is then converted into a single hash value.

Database Indexing: When indexing your music library, the application generates these hashes for every song and stores them in a database (a HashMap). Each hash is mapped to the song it came from and the exact time it occurred in that song.

Map<Hash, List<DataPoint(SongID, Time)>>

Matching: When you listen to a song, the application generates hashes from the microphone input in the same way. It then looks up these hashes in the database.

For every match found, it calculates the time offset (offset = time_in_db_song - time_in_recording).

If the song is correct, many different hashes will point to the same song with a consistent time offset.

The song with the highest number of matching offsets is declared the winner.

Technology Stack
Java 11+

Maven for dependency management

JTransforms for the Fast Fourier Transform (FFT) calculations.

mp3spi to enable the Java Sound API to read MP3 files.

Java Sound API for recording and processing audio.

Getting Started
Prerequisites
JDK 11 or newer.

Apache Maven.

A functional microphone.

A folder with some MP3 files to test with.

Setup and Usage
Clone the repository:

Bash

git clone <your-repository-url>
cd shazam-clone
Build the project:
This will download all the necessary dependencies using Maven.

Bash

mvn clean install
Run the application:

Bash

mvn exec:java -Dexec.mainClass="com.shazamclone.Main"
Step-by-Step Instructions
The application will present you with a command-line menu:

Index Your Music (Option 1):

First, you must index your music library.

Choose option 1 and provide the full path to the directory containing your MP3 files.

The application will scan the directory, process each song, and build the fingerprint database in memory.

Identify a Song (Option 2):

Once indexing is complete, choose option 2.

The program will start recording from your microphone for 10 seconds.

Play one of the songs you indexed near the microphone.

After recording, it will analyze the clip and print the best match from your library!

Project Structure
.
├── pom.xml               # Maven configuration
└── src/main/java/com/shazamclone/
    ├── Main.java         # Main entry point with the user menu
    ├── Config.java       # All configurable constants (audio format, FFT size, etc.)
    ├── AudioProcessor.java # Core logic: FFT, fingerprinting, and hashing
    ├── Database.java     # Manages the in-memory database and matching logic
    ├── model/
    │   ├── DataPoint.java  # Stores a songId and time for a hash match
    │   └── TimedHash.java  # Stores a hash and its time of occurrence
    └── utils/
        ├── AudioUtils.java # Helpers for recording audio and reading files
        └── FileUtils.java  # Helper for finding MP3 files in a directory
Limitations & Future Improvements
This is a simplified implementation and has several areas for improvement:

In-Memory Database: The fingerprint database is rebuilt every time the application starts. A persistent database like SQLite or simply serializing the map to a file would be a great improvement.

Noise Sensitivity: The current fingerprinting is simple and can be sensitive to background noise. More advanced algorithms could improve robustness.

Basic Hashing: The hashing function is basic. A more sophisticated method could reduce collisions and improve accuracy.

No GUI: The application is purely command-line based. A simple graphical user interface would make it more user-friendly.