import React from "react";
import "./RocketLoader.css";

function RocketLoader({ progress }) {

    const messages = [
        "Initializing AI Engine...",
        "Connecting to MongoDB...",
        "Warming Up Dashboard...",
        "Starting Spring Boot...",
        "Rendering Analytics...",
        "Ready for Liftoff..."
    ];

    const index = Math.min(
        Math.floor(progress / 20),
        messages.length - 1
    );

    return (
        <div className="rocket-container">

            <div className="stars"></div>
            <div className="stars-far"></div>
            <div className="nebula-glow"></div>

            <div className="orbit-scene">

                <div className="orbit-ring ring-1"></div>
                <div className="orbit-ring ring-2"></div>
                <div className="orbit-ring ring-3"></div>

                <div className="planet-core">
                    <span className="core-pulse"></span>
                </div>

                <div className="rocket-orbit">
                    <div className="rocket">
                        <svg
                            width="46"
                            height="46"
                            viewBox="0 0 64 64"
                            fill="none"
                        >
                            <path
                                d="M32 2C40 10 46 22 46 34C46 40 44 46 32 54C20 46 18 40 18 34C18 22 24 10 32 2Z"
                                fill="url(#rocketBody)"
                            />
                            <circle cx="32" cy="26" r="6" fill="#0f2b46" />
                            <circle cx="32" cy="26" r="3.4" fill="#7dd3fc" />
                            <path d="M18 34L8 46L18 42Z" fill="#f97316" />
                            <path d="M46 34L56 46L46 42Z" fill="#f97316" />
                            <defs>
                                <linearGradient
                                    id="rocketBody"
                                    x1="18" y1="2" x2="46" y2="54"
                                    gradientUnits="userSpaceOnUse"
                                >
                                    <stop stopColor="#f8fafc" />
                                    <stop offset="1" stopColor="#94a3b8" />
                                </linearGradient>
                            </defs>
                        </svg>
                        <div className="flame"></div>
                    </div>
                </div>

            </div>

            <h1 className="rocket-title">Launching Dashboard</h1>

            <p className="rocket-message" key={index}>
                {messages[index]}
            </p>

            <div className="progress">
                <div
                    className="progress-fill"
                    style={{ width: `${progress}%` }}
                />
                <div className="progress-shine"></div>
            </div>

            <h2 className="progress-percent">{progress}%</h2>

        </div>
    );
}

export default RocketLoader;
