import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import {RoomSettings, PlayerData, WordDatabase} from "./types";

admin.initializeApp();
const db = admin.database();

// Embedded word database (same as Android assets)
const WORDS_DB: WordDatabase = {
  categories: [
    {
      id: "food", name: "Pagkain", nameEn: "Food", icon: "🍜",
      words: [
        {display: "Adobo", english: "Adobo", tagalog: "Adobo"},
        {display: "Sinigang", english: "Sour Soup", tagalog: "Sinigang"},
        {display: "Lechon", english: "Roast Pig", tagalog: "Lechon"},
        {display: "Balut", english: "Fertilized Duck Egg", tagalog: "Balut"},
        {display: "Halo-Halo", english: "Mixed Shaved Ice", tagalog: "Halo-Halo"},
        {display: "Kare-Kare", english: "Oxtail Peanut Stew", tagalog: "Kare-Kare"},
        {display: "Sisig", english: "Sizzling Pork", tagalog: "Sisig"},
        {display: "Lumpia", english: "Spring Rolls", tagalog: "Lumpia"},
        {display: "Pancit", english: "Noodles", tagalog: "Pancit"},
        {display: "Bibingka", english: "Rice Cake", tagalog: "Bibingka"},
        {display: "Tapsilog", english: "Tapa + Sinangag + Itlog", tagalog: "Tapsilog"},
        {display: "Longganisa", english: "Filipino Sausage", tagalog: "Longganisa"},
        {display: "Champorado", english: "Chocolate Rice Porridge", tagalog: "Champorado"},
        {display: "Dinuguan", english: "Pork Blood Stew", tagalog: "Dinuguan"},
        {display: "Bulalo", english: "Bone Marrow Soup", tagalog: "Bulalo"},
      ],
    },
    {
      id: "places", name: "Lugar", nameEn: "Places", icon: "📍",
      words: [
        {display: "Boracay", english: "Boracay", tagalog: "Boracay"},
        {display: "Palawan", english: "Palawan", tagalog: "Palawan"},
        {display: "Intramuros", english: "Walled City", tagalog: "Intramuros"},
        {display: "Baguio", english: "Baguio City", tagalog: "Baguio"},
        {display: "Tagaytay", english: "Tagaytay", tagalog: "Tagaytay"},
        {display: "Vigan", english: "Vigan Heritage City", tagalog: "Vigan"},
        {display: "Siargao", english: "Siargao Island", tagalog: "Siargao"},
        {display: "Mayon Volcano", english: "Mayon Volcano", tagalog: "Bulkang Mayon"},
        {display: "BGC", english: "Bonifacio Global City", tagalog: "BGC"},
        {display: "Divisoria", english: "Divisoria Market", tagalog: "Divisoria"},
      ],
    },
    {
      id: "celebrities", name: "Sikat", nameEn: "Celebrities", icon: "🌟",
      words: [
        {display: "Vice Ganda", english: "Vice Ganda", tagalog: ""},
        {display: "Manny Pacquiao", english: "Manny Pacquiao", tagalog: ""},
        {display: "Anne Curtis", english: "Anne Curtis", tagalog: ""},
        {display: "Lea Salonga", english: "Lea Salonga", tagalog: ""},
        {display: "Sarah Geronimo", english: "Sarah Geronimo", tagalog: ""},
        {display: "Kathryn Bernardo", english: "Kathryn Bernardo", tagalog: ""},
        {display: "Daniel Padilla", english: "Daniel Padilla", tagalog: ""},
        {display: "Coco Martin", english: "Coco Martin", tagalog: ""},
      ],
    },
    {
      id: "culture", name: "Kultura", nameEn: "Culture", icon: "🎉",
      words: [
        {display: "Mano Po", english: "Blessing Gesture", tagalog: "Mano Po"},
        {display: "Bayanihan", english: "Community Spirit", tagalog: "Bayanihan"},
        {display: "Fiesta", english: "Town Festival", tagalog: "Pista"},
        {display: "Simbang Gabi", english: "Night Mass", tagalog: "Simbang Gabi"},
        {display: "Noche Buena", english: "Christmas Eve Feast", tagalog: "Noche Buena"},
        {display: "Barong Tagalog", english: "Formal Filipino Shirt", tagalog: "Barong Tagalog"},
        {display: "Parol", english: "Christmas Lantern", tagalog: "Parol"},
        {display: "Sinulog", english: "Sinulog Festival", tagalog: "Sinulog"},
      ],
    },
    {
      id: "slang", name: "Kalye", nameEn: "Slang", icon: "💬",
      words: [
        {display: "Petmalu", english: "Amazing", tagalog: "Petmalu"},
        {display: "Charot", english: "Just Kidding", tagalog: "Charot"},
        {display: "Sana All", english: "Wish That Was Me", tagalog: "Sana All"},
        {display: "Kilig", english: "Butterflies", tagalog: "Kilig"},
        {display: "Gigil", english: "Overwhelming Cuteness", tagalog: "Gigil"},
        {display: "Marites", english: "Gossiper", tagalog: "Marites"},
        {display: "Jowa", english: "Boyfriend/Girlfriend", tagalog: "Jowa"},
        {display: "Beshie", english: "Best Friend", tagalog: "Beshie"},
      ],
    },
  ],
};

function getRandomWord(categoryFilter: string) {
  let words: Array<{display: string; english: string; tagalog: string; category: string; categoryIcon: string}> = [];

  for (const cat of WORDS_DB.categories) {
    if (categoryFilter === "all" || cat.id === categoryFilter) {
      for (const w of cat.words) {
        words.push({...w, category: cat.nameEn, categoryIcon: cat.icon});
      }
    }
  }

  if (words.length === 0) {
    // Fallback to all words
    for (const cat of WORDS_DB.categories) {
      for (const w of cat.words) {
        words.push({...w, category: cat.nameEn, categoryIcon: cat.icon});
      }
    }
  }

  return words[Math.floor(Math.random() * words.length)];
}

// ============ CREATE ROOM ============
export const createRoom = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const uid = context.auth.uid;
  const settings: RoomSettings = {
    maxImpostors: Math.min(Math.max(data.maxImpostors || 1, 1), 3),
    timerMinutes: data.timerMinutes || 5,
    categoryFilter: data.categoryFilter || "all",
    mode: data.mode || "online",
  };
  const playerName: string = data.playerName || "Player";
  const playerAvatar: string = data.playerAvatar || "tarsier";

  // Generate unique 6-char room code
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let roomCode: string;
  let attempts = 0;
  do {
    roomCode = Array.from({length: 6}, () => chars[Math.floor(Math.random() * chars.length)]).join("");
    const existing = await db.ref(`rooms/${roomCode}`).once("value");
    if (!existing.exists()) break;
    attempts++;
  } while (attempts < 10);

  if (attempts >= 10) {
    throw new functions.https.HttpsError("unavailable", "Could not generate unique room code");
  }

  const playerData: PlayerData = {
    name: playerName,
    avatar: playerAvatar,
    isHost: true,
    isAlive: true,
    connected: true,
    joinedAt: Date.now(),
  };

  await db.ref(`rooms/${roomCode}`).set({
    hostUid: uid,
    status: "lobby",
    settings,
    players: {[uid]: playerData},
    createdAt: admin.database.ServerValue.TIMESTAMP,
  });

  return {roomCode};
});

// ============ JOIN ROOM ============
export const joinRoom = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const uid = context.auth.uid;
  const roomCode: string = data.roomCode;
  const playerName: string = data.playerName || "Player";
  const playerAvatar: string = data.playerAvatar || "tarsier";

  const roomRef = db.ref(`rooms/${roomCode}`);
  const roomSnap = await roomRef.once("value");

  if (!roomSnap.exists()) {
    throw new functions.https.HttpsError("not-found", "Ay! Walang ganyang room code, besh. Try again!");
  }

  const room = roomSnap.val();

  if (room.status !== "lobby") {
    throw new functions.https.HttpsError("failed-precondition", "Game already started! Hintay lang next round.");
  }

  const playerCount = room.players ? Object.keys(room.players).length : 0;
  if (playerCount >= 12) {
    throw new functions.https.HttpsError("resource-exhausted", "Room is full na! Max 12 players lang.");
  }

  const playerData: PlayerData = {
    name: playerName,
    avatar: playerAvatar,
    isHost: false,
    isAlive: true,
    connected: true,
    joinedAt: Date.now(),
  };

  await roomRef.child(`players/${uid}`).set(playerData);

  return {success: true, roomCode};
});

// ============ START GAME ============
export const startGame = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const uid = context.auth.uid;
  const roomCode: string = data.roomCode;

  const roomRef = db.ref(`rooms/${roomCode}`);
  const roomSnap = await roomRef.once("value");

  if (!roomSnap.exists()) {
    throw new functions.https.HttpsError("not-found", "Room not found");
  }

  const room = roomSnap.val();

  if (room.hostUid !== uid) {
    throw new functions.https.HttpsError("permission-denied", "Only the host can start the game!");
  }

  if (room.status !== "lobby") {
    throw new functions.https.HttpsError("failed-precondition", "Game already in progress");
  }

  const playerIds = Object.keys(room.players || {});
  if (playerIds.length < 4) {
    throw new functions.https.HttpsError("failed-precondition", "Need at least 4 players!");
  }

  const settings: RoomSettings = room.settings;
  const maxImpostors = Math.min(settings.maxImpostors, Math.floor(playerIds.length / 3));

  // Pick random word
  const word = getRandomWord(settings.categoryFilter);

  // Pick random impostors
  const shuffled = [...playerIds].sort(() => Math.random() - 0.5);
  const impostorIds = shuffled.slice(0, maxImpostors);

  // Assign roles privately
  const updates: Record<string, any> = {};
  for (const pid of playerIds) {
    const role = impostorIds.includes(pid) ? "impostor" : "crewmate";
    updates[`players/${pid}/role`] = role;
    updates[`players/${pid}/isAlive`] = true;
  }

  updates["status"] = "playing";
  updates["currentRound"] = {
    word: word.display,
    wordDisplay: word.display,
    wordEnglish: word.english,
    category: word.category,
    categoryIcon: word.categoryIcon,
    phase: "reveal",
    roundStartedAt: admin.database.ServerValue.TIMESTAMP,
    timerEndTime: Date.now() + settings.timerMinutes * 60 * 1000,
  };
  updates["votes"] = null;

  await roomRef.update(updates);

  return {success: true};
});

// ============ GET MY ROLE ============
export const getMyRole = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const uid = context.auth.uid;
  const roomCode: string = data.roomCode;

  const roomRef = db.ref(`rooms/${roomCode}`);
  const roomSnap = await roomRef.once("value");

  if (!roomSnap.exists()) {
    throw new functions.https.HttpsError("not-found", "Room not found");
  }

  const room = roomSnap.val();
  const player = room.players?.[uid];

  if (!player) {
    throw new functions.https.HttpsError("not-found", "You're not in this room!");
  }

  const role = player.role || "crewmate";
  const round = room.currentRound;

  if (role === "impostor") {
    return {
      role: "impostor",
      word: null,
      category: round?.category || "",
      categoryIcon: round?.categoryIcon || "",
    };
  } else {
    return {
      role: "crewmate",
      word: round?.word || "",
      wordEnglish: round?.wordEnglish || "",
      category: round?.category || "",
      categoryIcon: round?.categoryIcon || "",
    };
  }
});

// ============ SUBMIT VOTE ============
export const submitVote = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const uid = context.auth.uid;
  const roomCode: string = data.roomCode;
  const targetId: string = data.targetId;

  const roomRef = db.ref(`rooms/${roomCode}`);
  const roomSnap = await roomRef.once("value");

  if (!roomSnap.exists()) {
    throw new functions.https.HttpsError("not-found", "Room not found");
  }

  const room = roomSnap.val();

  // Record vote
  await roomRef.child(`votes/${uid}`).set(targetId);

  // Check if all alive players have voted
  const alivePlayers = Object.entries(room.players || {})
    .filter(([, p]: [string, any]) => p.isAlive)
    .map(([id]) => id);

  const votesSnap = await roomRef.child("votes").once("value");
  const votes = votesSnap.val() || {};
  const voterIds = Object.keys(votes);

  // Include the current vote
  if (!voterIds.includes(uid)) {
    voterIds.push(uid);
    votes[uid] = targetId;
  }

  if (voterIds.length >= alivePlayers.length) {
    // Tally votes
    const voteCounts: Record<string, number> = {};
    for (const target of Object.values(votes) as string[]) {
      voteCounts[target] = (voteCounts[target] || 0) + 1;
    }

    const maxVotes = Math.max(...Object.values(voteCounts));
    const topVoted = Object.entries(voteCounts).filter(([, c]) => c === maxVotes);

    let eliminatedId: string | null = null;
    if (topVoted.length === 1) {
      eliminatedId = topVoted[0][0];
    }

    const updates: Record<string, any> = {};

    if (eliminatedId) {
      updates[`players/${eliminatedId}/isAlive`] = false;

      const eliminatedPlayer = room.players[eliminatedId];
      const wasImpostor = eliminatedPlayer?.role === "impostor";

      // Check win conditions
      const remainingImpostors = Object.entries(room.players || {})
        .filter(([id, p]: [string, any]) => p.role === "impostor" && p.isAlive && id !== eliminatedId);
      const remainingCrewmates = Object.entries(room.players || {})
        .filter(([id, p]: [string, any]) => p.role === "crewmate" && p.isAlive && id !== eliminatedId);

      if (wasImpostor && remainingImpostors.length === 0) {
        // All impostors caught - but give last chance to guess
        updates["status"] = "impostor_guess";
        updates["currentRound/phase"] = "impostor_guess";
        updates["currentRound/caughtImpostorId"] = eliminatedId;
      } else if (remainingImpostors.length >= remainingCrewmates.length) {
        // Impostors win
        updates["status"] = "results";
        updates["currentRound/phase"] = "results";
        updates["results"] = {
          winner: "impostors",
          word: room.currentRound?.word,
        };
      } else {
        // Game continues
        updates["status"] = "playing";
        updates["currentRound/phase"] = "discussion";
        updates["currentRound/timerEndTime"] = Date.now() + (room.settings?.timerMinutes || 5) * 60 * 1000;
      }
    } else {
      // Tie - no elimination, continue
      updates["status"] = "playing";
      updates["currentRound/phase"] = "discussion";
      updates["currentRound/timerEndTime"] = Date.now() + (room.settings?.timerMinutes || 5) * 60 * 1000;
    }

    updates["votes"] = null; // Clear votes for next round
    updates["currentRound/lastVote"] = {
      eliminatedId,
      eliminatedName: eliminatedId ? room.players[eliminatedId]?.name : null,
      wasImpostor: eliminatedId ? room.players[eliminatedId]?.role === "impostor" : false,
      voteCounts,
    };

    await roomRef.update(updates);
  }

  return {success: true};
});

// ============ IMPOSTOR GUESS ============
export const impostorGuess = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const roomCode: string = data.roomCode;
  const guess: string = data.guess;

  const roomRef = db.ref(`rooms/${roomCode}`);
  const roomSnap = await roomRef.once("value");

  if (!roomSnap.exists()) {
    throw new functions.https.HttpsError("not-found", "Room not found");
  }

  const room = roomSnap.val();
  const correctWord = room.currentRound?.word || "";
  const isCorrect = guess.trim().toLowerCase() === correctWord.trim().toLowerCase();

  await roomRef.update({
    "status": "results",
    "currentRound/phase": "results",
    "results": {
      winner: isCorrect ? "impostors" : "crewmates",
      word: correctWord,
      impostorGuess: guess,
      guessCorrect: isCorrect,
    },
  });

  return {correct: isCorrect};
});

// ============ RESET ROOM ============
export const resetRoom = functions.https.onCall(async (data, context) => {
  if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in");

  const uid = context.auth.uid;
  const roomCode: string = data.roomCode;

  const roomRef = db.ref(`rooms/${roomCode}`);
  const roomSnap = await roomRef.once("value");

  if (!roomSnap.exists()) {
    throw new functions.https.HttpsError("not-found", "Room not found");
  }

  const room = roomSnap.val();
  if (room.hostUid !== uid) {
    throw new functions.https.HttpsError("permission-denied", "Only host can reset");
  }

  // Reset all players to alive, clear roles
  const updates: Record<string, any> = {
    status: "lobby",
    currentRound: null,
    votes: null,
    results: null,
  };

  for (const pid of Object.keys(room.players || {})) {
    updates[`players/${pid}/isAlive`] = true;
    updates[`players/${pid}/role`] = null;
  }

  await roomRef.update(updates);

  return {success: true};
});
