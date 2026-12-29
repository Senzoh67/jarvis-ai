
const statusText = document.getElementById("system-status");
const voiceStatus = document.getElementById("voice-status");
const assistantMessage = document.getElementById("assistant-message");
const listenButton = document.getElementById("listen-button");
const energyCore = document.getElementById("energy-core");

const SpeechRecognition =
  window.SpeechRecognition || window.webkitSpeechRecognition;

let recognition = null;
let isListening = false;
let isSpeaking = false;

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
  speech.rate = 0.94;
  speech.pitch = 0.88;
  speech.volume = 1;

  const voices = window.speechSynthesis.getVoices();

  const preferredVoice = voices.find(voice =>
    /david|daniel|mark|alex|james/i.test(voice.name)
  );

  if (preferredVoice) {
    speech.voice = preferredVoice;
  }

  speech.onstart = () => {
    isSpeaking = true;
    updateStatus("JARVIS SPEAKING");
    energyCore.classList.add("speaking");
  };

  speech.onend = () => {
    isSpeaking = false;
    energyCore.classList.remove("speaking");
    updateStatus("VOICE SYSTEM READY");
  };

  speech.onerror = () => {
    isSpeaking = false;
    energyCore.classList.remove("speaking");
    updateStatus("VOICE SYSTEM READY");
  };

  assistantMessage.textContent = message;
  window.speechSynthesis.speak(speech);
}

function processCommand(command) {
  const text = command.toLowerCase().trim();

  if (/hello|hey jarvis|hi jarvis/.test(text)) {
    speak("Good evening. JARVIS MK-Three is online. How may I assist you?");
  } else if (/your name|who are you/.test(text)) {
    speak("I am JARVIS MK-Three, your personal intelligence system.");
  } else if (/how are you|system status/.test(text)) {
    speak("All local voice systems are operational.");
  } else if (/what time|current time|time now/.test(text)) {
    const time = new Date().toLocaleTimeString("en-US", {
      hour: "numeric",
      minute: "2-digit"
    });
    speak("The current time is " + time);
  } else if (/what date|today's date|current date/.test(text)) {
    const date = new Date().toLocaleDateString("en-US", {
      weekday: "long",
      year: "numeric",
      month: "long",
      day: "numeric"
    });
    speak("Today is " + date);
  } else if (/stop speaking|be quiet|silence/.test(text)) {
    window.speechSynthesis.cancel();
    isSpeaking = false;
    energyCore.classList.remove("speaking");
    assistantMessage.textContent = "Standing by.";
    updateStatus("VOICE SYSTEM READY");
  } else if (/help|what can you do/.test(text)) {
    speak("I can respond to basic greetings, tell you the time and date, and report my local system status. My AI connection is not configured yet.");
  } else {
    speak("Command received. My advanced conversational intelligence is not connected yet.");
  }
}

function stopListening() {
  if (recognition && isListening) {
    recognition.stop();
  }
}

function startListening() {
  if (!SpeechRecognition) {
    assistantMessage.textContent =
      "Speech recognition is unavailable in this browser.";
    updateStatus("MICROPHONE NOT SUPPORTED");
    return;
  }

  if (isListening) return;

  if (isSpeaking) {
    window.speechSynthesis.cancel();
    isSpeaking = false;
  }

  recognition = new SpeechRecognition();
  recognition.lang = "en-US";
  recognition.continuous = false;
  recognition.interimResults = true;
  recognition.maxAlternatives = 1;

  recognition.onstart = () => {
    isListening = true;
    listenButton.textContent = "LISTENING...";
    updateStatus("LISTENING");
    assistantMessage.textContent = "Listening for your command...";
    energyCore.classList.add("listening");
  };

  recognition.onresult = event => {
    let transcript = "";

    for (let i = event.resultIndex; i < event.results.length; i++) {
      transcript += event.results[i][0].transcript;
    }

    assistantMessage.textContent = "Recognizing: " + transcript;

    if (event.results[event.results.length - 1].isFinal) {
      processCommand(transcript);
    }
  };

  recognition.onerror = event => {
    assistantMessage.textContent =
      "Microphone status: " + event.error;
    updateStatus("VOICE ERROR");
  };

  recognition.onend = () => {
    isListening = false;
    listenButton.textContent = "ACTIVATE JARVIS";
    energyCore.classList.remove("listening");

    if (!isSpeaking) {
      updateStatus("VOICE SYSTEM READY");
    }
  };

  try {
    recognition.start();
  } catch (error) {
    isListening = false;
    updateStatus("VOICE SYSTEM READY");
    assistantMessage.textContent =
      "Could not activate microphone. Please try again.";
  }
}

listenButton.addEventListener("click", startListening);

if ("speechSynthesis" in window) {
  window.speechSynthesis.onvoiceschanged = () => {
    window.speechSynthesis.getVoices();
  };
}

updateStatus("VOICE SYSTEM READY");
assistantMessage.textContent =
  "Good evening. JARVIS MK-Three is standing by.";
