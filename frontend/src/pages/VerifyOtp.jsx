import { useLocation, useNavigate } from "react-router-dom";
import { useState } from "react";
import { Activity, ShieldCheck } from "lucide-react";
import RocketLoader from "../components/RocketLoader";
import api from "../services/api";
import "../styles/Login.css";

function VerifyOtp() {

    const navigate = useNavigate();
    const location = useLocation();

    const { email, purpose } = location.state || {};

    const [otp, setOtp] = useState("");
    const [loading, setLoading] = useState(false);
    const [progress, setProgress] = useState(0);

    const redirectByRole = (role) => {

        let value = 0;
        setLoading(true);

        const timer = setInterval(() => {
            value += 2;
            setProgress(value);

            if (value >= 100) {
                clearInterval(timer);
                navigate(role === "ADMIN" ? "/admin" : "/client");
            }
        }, 60);
    };

    const verify = async (e) => {

        e.preventDefault();

        if (!email || !purpose) {
            window.alert("Missing email/purpose. Please try again.");
            navigate("/");
            return;
        }

        try {

            if (purpose === "LOGIN") {

                // Step 2 of login: verify OTP, backend returns the JWT
                const res = await api.post("/auth/verify-login-otp", {
                    email,
                    otp,
                    purpose: "LOGIN"
                });

                localStorage.setItem("token", res.data.token);
                localStorage.setItem("role", res.data.role);
                localStorage.setItem("username", res.data.username);
                localStorage.setItem("email", res.data.email);

                redirectByRole(res.data.role);

            } else {

                // Registration email verification
                await api.post("/auth/verify-registration", {
                    email,
                    otp,
                    purpose
                });

                alert("Verification Successful. You can now log in.");

                navigate("/");
            }

        } catch (err) {

            window.alert(
                err.response?.data?.message ||
                "Invalid OTP"
            );
        }
    };

    if (loading) {
        return <RocketLoader progress={progress} />;
    }

    return (

        <div className="login-page">

            <div className="login-shell">

                <div className="left-panel">

                    <div className="brand-icon">
                        <Activity color="#4f46e5" strokeWidth={2.5} />
                    </div>

                    <h1>
                        {purpose === "LOGIN" ? "Login Verification" : "Email Verification"}
                    </h1>

                    <p>
                        Enter the OTP sent to {email || "your email"} to
                        continue securely.
                    </p>

                    <div className="brand-badge">
                        Feedback Analytics Platform
                    </div>

                </div>

                <div className="right-panel">

                    <div className="login-card">

                        <h2>Verify OTP</h2>
                        <p className="login-subtitle">
                            This is valid for 5 minutes.
                        </p>

                        <form onSubmit={verify}>

                            <div className="input-group">

                                <label>One-Time Password</label>

                                <input
                                    value={otp}
                                    onChange={(e) => setOtp(e.target.value)}
                                    placeholder="Enter 6-digit OTP"
                                    maxLength={6}
                                    required
                                />

                            </div>

                            <button
                                className="login-btn"
                                type="submit"
                            >
                                <ShieldCheck
                                    size={16}
                                    style={{ verticalAlign: "-3px", marginRight: "8px" }}
                                />
                                Verify OTP
                            </button>

                        </form>

                    </div>

                </div>

            </div>

        </div>
    );
}

export default VerifyOtp;
