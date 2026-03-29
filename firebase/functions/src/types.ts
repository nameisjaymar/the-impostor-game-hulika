export interface RoomSettings {
  maxImpostors: number;
  timerMinutes: number;
  categoryFilter: string;
  mode: "online" | "local";
}

export interface PlayerData {
  name: string;
  avatar: string;
  isHost: boolean;
  isAlive: boolean;
  connected: boolean;
  role?: "crewmate" | "impostor";
  joinedAt: number;
}

export interface WordEntry {
  display: string;
  english: string;
  tagalog: string;
}

export interface WordCategory {
  id: string;
  name: string;
  nameEn: string;
  icon: string;
  words: WordEntry[];
}

export interface WordDatabase {
  categories: WordCategory[];
}

export interface RoomData {
  hostUid: string;
  status: "lobby" | "playing" | "voting" | "impostor_guess" | "results";
  settings: RoomSettings;
  players: Record<string, PlayerData>;
  currentRound?: {
    word: string;
    wordDisplay: string;
    category: string;
    categoryIcon: string;
    phase: string;
    roundStartedAt: number;
  };
  createdAt: number;
}
