
const statusText = document.getElementById("system-status");
const voiceStatus = document.getElementById("voice-status");
const assistantMessage = document.getElementById("assistant-message");
const listenButton = document.getElementById("listen-button");
const energyCore = document.getElementById("energy-core");

const SpeechRecognition =
  window.SpeechRecognition || window.webkitSpeechRecognition;

let recognition;
let isListening = false;

function updateStatus(message) {
  statusText.textContent = message;
  voiceStatus.textContent = message;
}

function speak(message) {
  if (!("speechSynthesis" in window)) {
    assistantMessage.textContent = message;
    return;
  }

  window.speechSynthesis.cancel();

  const speech = new SpeechSynthesisUtterance(message);
  speech.lang = "en-US";
  speech.rate = 0.92;
  speech.pitch = 0.85;
  speech.volume = 1;

  const voices = window.speechSynthesis.getVoices();

  const maleVoice = voices.find(voice =>
    /male|david|mark|daniel|alex|james/i.test(voice.name)
  );

  if (maleVoice) {
    speech.voice = maleVoice;
  }

  speech.onstart = () => {
    updateStatus("JARVIS SPEAKING");
    energyCore.classList.add("speaking");
  };

  speech.onend = () => {
    energyCore.classList.remove("speaking");
    updateStatus("VOICE SYSTEM READY");
  };

  assistantMessage.textContent = message;
  window.speechSynthesis.speak(speech);
}

function processCommand(command) {
  const text = command.toLowerCase().trim();

  if (text.includes("hello") || text.includes("hey jarvis")) {
    speak("Hello. JARVIS MK-Three is online. How may I assist you?");
  } else if (text.includes("your name")) {
    speak("I am JARVIS MK-Three, your personal intelligence system.");
  } else if (text.includes("how are you")) {
    speak("All systems are operational. I am ready to assist you.");
  } else if (text.includes("time")) {
    const time = new Date().toLocaleTimeString("en-US", {
      hour: "numeric",
      minute: "2-digit"
    });
    speak("The current time is " + time);
  } else if (text.includes("date")) {
    const date = new Date().toLocaleDateString("en-US", {
      weekday: "long",
      year: "numeric",
      month: "long",
      day: "numeric"
    });
    speak("Today's date is " + date);
  } else if (text.includes("stop speaking") || text.includes("be quiet")) {
    window.speechSynthesis.cancel();
    assistantMessage.textContent = "Standing by.";
    updateStatus("VOICE SYSTEM READY");
  } else {
    speak("I heard you say: " + command +
      ". My conversational intelligence connection is not configured yet.");
  }
}

function stopListening() {
  if (recognition && isListening) {
    recognition.stop();
  }
}

function startListening() {
  if (!SpeechRecognition) {
    speak("Speech recognition is not supported in this browser. Please try a compatible browser.");
    updateStatus("MICROPHONE NOT SUPPORTED");
    return;
  }

  if (isListening) return;

  recognition = new SpeechRecognition();
  recognition.lang = "en-US";
  recognition.continuous = false;
  recognition.interimResults = false;
  recognition.maxAlternatives = 1;

  recognition.onstart = () => {
    isListening = true;
    listenButton.textContent = "LISTENING...";
    updateStatus("LISTENING");
    assistantMessage.textContent = "I am listening.";
  };

  recognition.onresult = event => {
    const command = event.results[0][0].transcript;
    assistantMessage.textContent = "You said: " + command;
    processCommand(command);
  };

  recognition.onerror = event => {
    assistantMessage.textContent = "Voice recognition error: " + event.error;
    updateStatus("VOICE ERROR");
  };

  recognition.onend = () => {
    isListening = false;
    listenButton.textContent = "ACTIVATE JARVIS";

    if (statusText.textContent === "LISTENING") {
      updateStatus("VOICE SYSTEM READY");
    }
  };

  try {
    recognition.start();
  } catch (error) {
    isListening = false;
    updateStatus("VOICE SYSTEM READY");
    assistantMessage.textContent = "Could not start microphone. Please try again.";
  }
}

listenButton.addEventListener("click", startListening);

if ("speechSynthesis" in window) {
  window.speechSynthesis.onvoiceschanged = () => {
    window.speechSynthesis.getVoices();
  };
}

updateStatus("VOICE SYSTEM READY");
assistantMessage.textContent = "Good evening. I am standing by.";
