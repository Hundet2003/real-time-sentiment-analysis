import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Eye, EyeOff, Activity } from "lucide-react";
import api from "../services/api";
import "../styles/Login.css";

function Register() {

    const navigate = useNavigate();

    useEffect(() => {
        document.title = "Register";
    }, []);

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const [form, setForm] = useState({
        userId: "",
        username: "",
        mobileNumber: "",
        email: "",
        password: "",
        confirmPassword: "",
        businessType: "",
        otherBusinessType: ""
    });

    const changeHandler = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

    const passwordRule = /^[A-Z].{7,19}$/;

    const register = async (e) => {

        e.preventDefault();

        if (!passwordRule.test(form.password)) {
            alert(
                "Password must start with a capital letter and be " +
                "8-20 characters long."
            );
            return;
        }

        if (form.password !== form.confirmPassword) {
            alert("Passwords do not match.");
            return;
        }

        try {

            await api.post("/auth/register", {
                ...form,
                businessType:
                    form.businessType === "Other"
                        ? form.otherBusinessType
                        : form.businessType
            });

            alert("OTP sent to your email.");

            navigate("/verify-otp", {
                state: {
                    email: form.email,
                    purpose: "REGISTER"
                }
            });

        } catch (err) {

            alert(
                err.response?.data?.message ||
                "Registration Failed"
            );
        }
    };

    return (

        <div className="login-page">

            <div className="login-shell">

                <div className="left-panel">

                    <div className="brand-icon">
                        <Activity color="#4f46e5" strokeWidth={2.5} />
                    </div>

                    <h1>Create Account</h1>

                    <p>
                        Join the Sentiment Intelligence platform and start
                        turning feedback into insight.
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

                        <h2>Register</h2>
                        <p className="login-subtitle">
                            Create your client account to get started
                        </p>

                        <form onSubmit={register}>

                            <div className="form-row-two">

                                <div className="input-group">
                                    <label>User ID</label>
                                    <input
                                        name="userId"
                                        placeholder="Choose a User ID"
                                        value={form.userId}
                                        onChange={changeHandler}
                                        required
                                    />
                                </div>

                                <div className="input-group">
                                    <label>Name</label>
                                    <input
                                        name="username"
                                        placeholder="Your full name"
                                        value={form.username}
                                        onChange={changeHandler}
                                        required
                                    />
                                </div>

                            </div>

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
                                <label>Mobile Number</label>
                                <input
                                    name="mobileNumber"
                                    placeholder="10-digit mobile number"
                                    value={form.mobileNumber}
                                    onChange={changeHandler}
                                    required
                                />
                            </div>

                            <div className="form-row-two">

                                <div className="input-group">
                                    <label>Password</label>
                                    <div className="password-wrapper">
                                        <input
                                            type={showPassword ? "text" : "password"}
                                            name="password"
                                            placeholder="Create password"
                                            value={form.password}
                                            onChange={changeHandler}
                                            maxLength={20}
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
                                    <small style={{ color: "#94a3b8" }}>
                                        Must start with a capital letter, 8-20 characters
                                    </small>
                                </div>

                                <div className="input-group">
                                    <label>Confirm Password</label>
                                    <div className="password-wrapper">
                                        <input
                                            type={showConfirmPassword ? "text" : "password"}
                                            name="confirmPassword"
                                            placeholder="Repeat password"
                                            value={form.confirmPassword}
                                            onChange={changeHandler}
                                            required
                                        />
                                        <button
                                            type="button"
                                            className="password-toggle"
                                            onClick={() =>
                                                setShowConfirmPassword(!showConfirmPassword)
                                            }
                                            tabIndex={-1}
                                        >
                                            {showConfirmPassword
                                                ? <EyeOff size={19} />
                                                : <Eye size={19} />}
                                        </button>
                                    </div>
                                </div>

                            </div>

                            <div className="input-group">

                                <label>Business Type</label>

                                <select
                                    name="businessType"
                                    value={form.businessType}
                                    onChange={changeHandler}
                                    required
                                >
                                    <option value="">Select Business</option>
                                    <option value="Education">Education</option>
                                    <option value="Healthcare">Healthcare</option>
                                    <option value="Banking">Banking</option>
                                    <option value="Retail">Retail</option>
                                    <option value="E-Commerce">E-Commerce</option>
                                    <option value="IT">IT</option>
                                    <option value="Manufacturing">Manufacturing</option>
                                    <option value="Telecommunication">Telecommunication</option>
                                    <option value="Hospitality">Hospitality</option>
                                    <option value="Travel">Travel</option>
                                    <option value="Other">Other</option>
                                </select>

                            </div>

                            {form.businessType === "Other" && (

                                <div className="input-group">

                                    <label>Enter Business Name</label>

                                    <input
                                        type="text"
                                        name="otherBusinessType"
                                        placeholder="Your Business"
                                        value={form.otherBusinessType}
                                        onChange={changeHandler}
                                    />

                                </div>

                            )}

                            <button
                                className="login-btn"
                                type="submit"
                                style={{ marginTop: "6px" }}
                            >
                                Create Account
                            </button>

                        </form>

                        <div className="bottom-banner">
                            <span>Already have an account?</span>
                            <a href="/" className="bottom-banner-btn">
                                Sign In
                            </a>
                        </div>

                    </div>

                </div>

            </div>

        </div>

    );
}

export default Register;
