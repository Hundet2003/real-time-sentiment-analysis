import { useLocation, useNavigate } from "react-router-dom";
import { useState } from "react";
import { Activity, Eye, EyeOff } from "lucide-react";
import api from "../services/api";
import "../styles/Login.css";

function ResetPassword() {

    const navigate = useNavigate();
    const location = useLocation();

    const email = location.state?.email || "";

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const [form, setForm] = useState({
        otp: "",
        newPassword: "",
        confirmPassword: ""
    });

    const changeHandler = (e) => {

        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

    const resetPassword = async (e) => {

        e.preventDefault();

        try {

            await api.post("/auth/reset-password", {
                email,
                otp: form.otp,
                newPassword: form.newPassword,
                confirmPassword: form.confirmPassword
            });

            alert("Password Updated Successfully");

            navigate("/");

        } catch (err) {

            alert(
                err.response?.data?.message ||
                "Reset Failed"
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

                    <h1>Reset Password</h1>

                    <p>Create a new secure password for your account.</p>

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

                        <h2>Reset Password</h2>
                        <p className="login-subtitle">
                            Enter the OTP and choose a new password
                        </p>

                        <form onSubmit={resetPassword}>

                            <div className="input-group">
                                <label>OTP</label>
                                <input
                                    name="otp"
                                    placeholder="Enter 6-digit OTP"
                                    value={form.otp}
                                    onChange={changeHandler}
                                    required
                                />
                            </div>

                            <div className="input-group">
                                <label>New Password</label>
                                <div className="password-wrapper">
                                    <input
                                        type={showPassword ? "text" : "password"}
                                        name="newPassword"
                                        placeholder="Enter new password"
                                        value={form.newPassword}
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
                                <label>Confirm Password</label>
                                <div className="password-wrapper">
                                    <input
                                        type={showConfirmPassword ? "text" : "password"}
                                        name="confirmPassword"
                                        placeholder="Repeat new password"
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

                            <button
                                className="login-btn"
                                type="submit"
                            >
                                Reset Password
                            </button>

                        </form>

                    </div>

                </div>

            </div>

        </div>

    );
}

export default ResetPassword;
