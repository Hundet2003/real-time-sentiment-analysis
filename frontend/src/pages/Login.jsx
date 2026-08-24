import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { GoogleLogin } from "@react-oauth/google";
import { Eye, EyeOff, Activity } from "lucide-react";
import RocketLoader from "../components/RocketLoader";
import api from "../services/api";
import "../styles/Login.css";

function Login() {

    const navigate = useNavigate();

    useEffect(() => {
        document.title = "Login";
    }, []);

    const [loading, setLoading] = useState(false);
    const [progress, setProgress] = useState(0);
    const [showPassword, setShowPassword] = useState(false);

    const [form, setForm] = useState({
        email: "",
        password: "",
        role: "CLIENT"
    });

    const changeHandler = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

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

    // Step 1: validate email + password. Backend sends an OTP and does
    // NOT return a token yet.
    const login = async (e) => {

        e.preventDefault();

        try {

            const res = await api.post("/auth/login", form);

            if (res.data.otpRequired) {
                navigate("/verify-otp", {
                    state: {
                        email: res.data.email,
                        purpose: "LOGIN"
                    }
                });
                return;
            }

            // Admins get a token straight away, no OTP step.
            if (res.data.token) {
                localStorage.setItem("token", res.data.token);
                localStorage.setItem("role", res.data.role);
                localStorage.setItem("username", res.data.username);
                localStorage.setItem("email", res.data.email);

                redirectByRole(res.data.role);
            }

        } catch (err) {

            window.alert(
                err.response?.data?.message ||
                "Invalid Credentials"
            );
        }
    };

    // Google Sign-In: the credential returned here IS the Google ID token
    // (a JWT). We send it straight to the backend for verification.
    const handleGoogleSuccess = async (credentialResponse) => {

        try {

            const res = await api.post("/auth/google", {
                idToken: credentialResponse.credential
            });

            if (res.data.needsRegistration) {
                navigate("/google-complete-registration", {
                    state: {
                        idToken: credentialResponse.credential,
                        email: res.data.email
                    }
                });
                return;
            }

            localStorage.setItem("token", res.data.token);
            localStorage.setItem("role", res.data.role);
            localStorage.setItem("username", res.data.username);
            localStorage.setItem("email", res.data.email);

            redirectByRole(res.data.role);

        } catch (err) {

            window.alert(
                err.response?.data?.message ||
                "Google Sign-In Failed"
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

                    <h1>Sentiment Intelligence</h1>

                    <p>
                        Real-time NLP analysis of customer feedback,
                        powered by AI.
                    </p>

                    <div className="brand-graph">

                        <div className="brand-graph-header">
                            <span className="brand-graph-label">
                                Sentiment Trend
                            </span>
                            <span className="brand-graph-value">
                                ▲ 24.6%
                            </span>
                        </div>

                        <svg viewBox="0 0 280 90" preserveAspectRatio="none">
                            <defs>
                                <linearGradient id="areaFill" x1="0" y1="0" x2="0" y2="1">
                                    <stop offset="0%" stopColor="#7dd3fc" stopOpacity="0.45" />
                                    <stop offset="100%" stopColor="#7dd3fc" stopOpacity="0" />
                                </linearGradient>
                            </defs>

                            <path
                                className="brand-graph-area"
                                d="M0,70 L30,58 L60,64 L90,42 L120,48 L150,28 L180,34 L210,16 L240,22 L280,6 L280,90 L0,90 Z"
                                fill="url(#areaFill)"
                            />

                            <path
                                className="brand-graph-line"
                                d="M0,70 L30,58 L60,64 L90,42 L120,48 L150,28 L180,34 L210,16 L240,22 L280,6"
                            />

                            <circle
                                className="brand-graph-dot"
                                cx="280" cy="6" r="4.5"
                                fill="#4ade80"
                            />
                        </svg>

                        <div className="brand-graph-bars">
                            <div className="brand-graph-bar" style={{ height: "40%", animationDelay: "0.1s" }} />
                            <div className="brand-graph-bar" style={{ height: "65%", animationDelay: "0.2s" }} />
                            <div className="brand-graph-bar" style={{ height: "50%", animationDelay: "0.3s" }} />
                            <div className="brand-graph-bar" style={{ height: "80%", animationDelay: "0.4s" }} />
                            <div className="brand-graph-bar" style={{ height: "60%", animationDelay: "0.5s" }} />
                            <div className="brand-graph-bar" style={{ height: "90%", animationDelay: "0.6s" }} />
                            <div className="brand-graph-bar" style={{ height: "70%", animationDelay: "0.7s" }} />
                        </div>

                    </div>

                    <div className="brand-badge">
                        Feedback Analytics Platform
                    </div>

                </div>

                <div className="right-panel">

                    <div className="login-card">

                        <h2>Sign In</h2>
                        <p className="login-subtitle">
                            Enter your credentials to access the dashboard
                        </p>

                        <form onSubmit={login}>

                            <div className="input-group">
                                <label>Email</label>
                                <input
                                    type="email"
                                    name="email"
                                    placeholder="you@example.com"
                                    value={form.email}
                                    onChange={changeHandler}
                                    required
                                />
                            </div>

                            <div className="input-group">
                                <label>Password</label>
                                <div className="password-wrapper">
                                    <input
                                        type={showPassword ? "text" : "password"}
                                        name="password"
                                        placeholder="Enter your password"
                                        value={form.password}
                                        onChange={changeHandler}
                                        required
                                    />
                                    <button
                                        type="button"
                                        className="password-toggle"
                                        onClick={() => setShowPassword(!showPassword)}
                                        tabIndex={-1}
                                    >
                                        {showPassword
                                            ? <EyeOff size={19} />
                                            : <Eye size={19} />}
                                    </button>
                                </div>
                            </div>

                            <div className="input-group">
                                <label>Login As</label>
                                <select
                                    name="role"
                                    value={form.role}
                                    onChange={changeHandler}
                                >
                                    <option value="CLIENT">Client</option>
                                    <option value="ADMIN">Admin</option>
                                </select>
                            </div>

                            <div className="forgot-row">
                                <a href="/forgot-password">Forgot Password?</a>
                            </div>

                            <button className="login-btn" type="submit">
                                Sign In
                            </button>

                            <div className="divider">
                                <span>OR</span>
                            </div>

                            <div className="google-btn-wrapper">
                                <GoogleLogin
                                    onSuccess={handleGoogleSuccess}
                                    onError={() =>
                                        window.alert("Google Sign-In Failed")
                                    }
                                    shape="pill"
                                    text="signin_with"
                                    width="100%"
                                />
                            </div>

                        </form>

                        <div className="bottom-banner">
                            <span>New to Sentiment Intelligence?</span>
                            <a href="/register" className="bottom-banner-btn">
                                Register
                            </a>
                        </div>

                    </div>

                </div>

            </div>

        </div>
    );
}

export default Login;
