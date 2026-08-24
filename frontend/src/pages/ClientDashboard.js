import React, {
    useCallback,
    useEffect,
    useMemo,
    useState
} from "react";

import api from "../services/api";

import {
    Chart as ChartJS,
    ArcElement,
    Tooltip,
    Legend,
    CategoryScale,
    LinearScale,
    RadialLinearScale,
    PointElement,
    LineElement,
    BarElement,
    Filler
} from "chart.js";

import {
    Doughnut,
    Line,
    Bar,
    Radar
} from "react-chartjs-2";

import {
    UploadCloud,
    MessageSquare,
    TrendingUp,
    AlertCircle,
    CheckCircle,
    MinusCircle,
    Activity,
    Hash,
    X,
    Calendar,
    Inbox,
    RefreshCw,
    Download,
    Trash2,
    LogOut,
    Search
} from "lucide-react";


ChartJS.register(
    ArcElement,
    Tooltip,
    Legend,
    CategoryScale,
    LinearScale,
    RadialLinearScale,
    PointElement,
    LineElement,
    BarElement,
    Filler
);


function ClientDashboard() {

    const [stats, setStats] = useState({
        total: 0,
        positive: 0,
        negative: 0,
        neutral: 0
    });

    const [trendData, setTrendData] = useState(null);
    const [keywordData, setKeywordData] = useState({});
    const [pillarData, setPillarData] = useState({});

    const [feedbackPage, setFeedbackPage] = useState(null);

    const [file, setFile] = useState(null);
    const [loading, setLoading] = useState(false);
    const [clearingData, setClearingData] = useState(false);

    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");

    const [selectedKeyword, setSelectedKeyword] = useState(null);

    const [currentPage, setCurrentPage] = useState(0);
    const [searchText, setSearchText] = useState("");
    const [sentimentFilter, setSentimentFilter] = useState("");
    const [sortBy, setSortBy] = useState("createdAt");
    const [sortDirection, setSortDirection] = useState("desc");

    const [lastUpdated, setLastUpdated] = useState(null);
    const [dashboardError, setDashboardError] = useState("");

    const [activeAlert, setActiveAlert] = useState(null);


    useEffect(() => {
        document.title = "Client Dashboard";
    }, []);


    const dateQueryString = useMemo(() => {
        if (startDate && endDate) {
            return `?startDate=${startDate}&endDate=${endDate}`;
        }

        return "";
    }, [startDate, endDate]);


    const fetchDashboardData = useCallback(async () => {
        try {
            setDashboardError("");

            const [
                statsResponse,
                keywordsResponse
            ] = await Promise.all([
                api.get(`/dashboard/stats${dateQueryString}`),
                api.get(`/dashboard/keywords${dateQueryString}`)
            ]);

            setStats(statsResponse.data);
            setKeywordData(keywordsResponse.data);

            try {
                const pillarsResponse = await api.get(
                    `/dashboard/pillars${dateQueryString}`
                );

                setPillarData(pillarsResponse.data);

            } catch (error) {
                console.warn(
                    "Business pillar data is not available yet.",
                    error
                );

                setPillarData({});
            }

            try {
                const activeAlertResponse = await api.get(
                    "/alerts/active"
                );

                if (activeAlertResponse.data.active) {
                    setActiveAlert(
                        activeAlertResponse.data.alert
                    );
                } else {
                    setActiveAlert(null);
                }

            } catch (error) {
                console.warn(
                    "Alert service is not available yet.",
                    error
                );

                setActiveAlert(null);
            }

            setLastUpdated(new Date());

        } catch (error) {
            console.error("Could not load dashboard:", error);

            setDashboardError(
                error.response?.data?.message ||
                "Could not load dashboard data. Please try again."
            );
        }
    }, [dateQueryString]);


    const fetchTrendData = useCallback(async () => {
        try {
            const trendResponse = await api.get(
                `/dashboard/trends${dateQueryString}`
            );

            setTrendData(trendResponse.data);

        } catch (error) {
            console.error("Could not load trend data:", error);

            setDashboardError(
                error.response?.data?.message ||
                "Could not load trend data."
            );
        }
    }, [dateQueryString]);


    const fetchPaginatedFeedback = useCallback(async () => {
        try {
            const params = new URLSearchParams({
                page: currentPage.toString(),
                size: "10",
                search: searchText,
                sentiment: sentimentFilter,
                sortBy,
                direction: sortDirection
            });

            if (startDate && endDate) {
                params.append("startDate", startDate);
                params.append("endDate", endDate);
            }

            const response = await api.get(
                `/dashboard/feedback?${params.toString()}`
            );

            setFeedbackPage(response.data);

        } catch (error) {
            console.error(
                "Could not load feedback table:",
                error
            );
        }

    }, [
        currentPage,
        searchText,
        sentimentFilter,
        sortBy,
        sortDirection,
        startDate,
        endDate
    ]);


    const refreshNow = useCallback(async () => {
        await Promise.all([
            fetchDashboardData(),
            fetchTrendData(),
            fetchPaginatedFeedback()
        ]);
    }, [
        fetchDashboardData,
        fetchTrendData,
        fetchPaginatedFeedback
    ]);


    /*
     * Initial load, date-filter refresh,
     * and automatic refresh every 60 seconds.
     */
    useEffect(() => {
        const dateRangeIsValid =
            (startDate && endDate) ||
            (!startDate && !endDate);

        if (!dateRangeIsValid) {
            return;
        }

        refreshNow();

        const refreshTimer = setInterval(() => {
            refreshNow();
        }, 60000);

        return () => clearInterval(refreshTimer);

    }, [
        startDate,
        endDate,
        refreshNow
    ]);


    /*
     * Reload only table data when user changes
     * search, sentiment, sorting, or page number.
     */
    useEffect(() => {
        fetchPaginatedFeedback();
    }, [
        fetchPaginatedFeedback
    ]);


    const handleUpload = async (event) => {
        event.preventDefault();

        if (!file) {
            alert("Please select a CSV file first.");
            return;
        }

        if (!file.name.toLowerCase().endsWith(".csv")) {
            alert("Please select a valid CSV file.");
            return;
        }

        if (file.size > 50 * 1024 * 1024) {
            alert("Maximum allowed file size is 50 MB.");
            return;
        }

        setLoading(true);

        const formData = new FormData();
        formData.append("file", file);

        try {
            const response = await api.post(
                "/upload",
                formData,
                {
                    headers: {
                        "Content-Type": "multipart/form-data"
                    }
                }
            );

            alert(
                response.data?.message ||
                "CSV uploaded and processed successfully."
            );

            setCurrentPage(0);

            await refreshNow();

        } catch (error) {
            alert(
                error.response?.data?.message ||
                "Could not upload and process the CSV."
            );

        } finally {
            setLoading(false);
            setFile(null);
        }
    };


    const handleCleanSlate = async () => {
        const confirmed = window.confirm(
            "Clean Slate will permanently delete all your uploaded feedback, charts, and analysis results. This cannot be undone. Continue?"
        );

        if (!confirmed) {
            return;
        }

        setClearingData(true);

        try {
            const response = await api.delete("/dashboard/feedback");

            alert(
                response.data?.message ||
                "Your feedback data was deleted successfully."
            );

            setCurrentPage(0);
            setSearchText("");
            setSentimentFilter("");
            setSelectedKeyword(null);

            await refreshNow();
        } catch (error) {
            alert(
                error.response?.data?.message ||
                "Could not delete your feedback data."
            );
        } finally {
            setClearingData(false);
        }
    };
    const clearDates = () => {
        setStartDate("");
        setEndDate("");
        setCurrentPage(0);
    };


    const setQuickRange = (days) => {
        const today = new Date();

        const firstDate = new Date();
        firstDate.setDate(today.getDate() - (days - 1));

        const formatDate = (date) =>
            date.toISOString().split("T")[0];

        setStartDate(formatDate(firstDate));
        setEndDate(formatDate(today));
        setCurrentPage(0);
    };


    const downloadFile = async (exportType, extension) => {
        try {
            const params = new URLSearchParams();

            if (startDate && endDate) {
                params.append("startDate", startDate);
                params.append("endDate", endDate);
            }

            if (sentimentFilter) {
                params.append(
                    "sentiment",
                    sentimentFilter
                );
            }

            const query = params.toString()
                ? `?${params.toString()}`
                : "";

            const response = await api.get(
                `/export/${exportType}${query}`,
                {
                    responseType: "blob"
                }
            );

            const downloadUrl = window.URL.createObjectURL(
                new Blob([response.data])
            );

            const link = document.createElement("a");

            link.href = downloadUrl;

            link.download =
                `sentiment_export_${new Date()
                    .toISOString()
                    .replace(/[:.]/g, "-")}.${extension}`;

            document.body.appendChild(link);
            link.click();
            link.remove();

            window.URL.revokeObjectURL(downloadUrl);

        } catch (error) {
            alert(
                error.response?.data?.message ||
                `Could not export ${extension.toUpperCase()} file.`
            );
        }
    };


    const downloadCsv = () => {
        downloadFile("csv", "csv");
    };


    const downloadPdf = () => {
        downloadFile("pdf", "pdf");
    };


    const logout = () => {
        localStorage.clear();
        window.location.href = "/";
    };


    const doughnutConfig = {
        labels: [
            "Positive",
            "Neutral",
            "Negative"
        ],

        datasets: [
            {
                data: [
                    stats.positive,
                    stats.neutral,
                    stats.negative
                ],

                backgroundColor: [
                    "#10B981",
                    "#9CA3AF",
                    "#EF4444"
                ],

                borderWidth: 0,
                hoverOffset: 5
            }
        ]
    };


    const lineConfig = trendData
        ? {
            labels: trendData.labels,

            datasets: [
                {
                    label: "Positive",
                    data: trendData.positive,
                    borderColor: "#10B981",
                    backgroundColor:
                        "rgba(16, 185, 129, 0.10)",
                    fill: true,
                    tension: 0.4,
                    pointRadius: 3,
                    pointHoverRadius: 6
                },

                {
                    label: "Negative",
                    data: trendData.negative,
                    borderColor: "#EF4444",
                    backgroundColor:
                        "rgba(239, 68, 68, 0.10)",
                    fill: true,
                    tension: 0.4,
                    pointRadius: 3,
                    pointHoverRadius: 6
                },

                {
                    label: "Neutral",
                    data: trendData.neutral,
                    borderColor: "#9CA3AF",
                    backgroundColor:
                        "rgba(156, 163, 175, 0.10)",
                    fill: true,
                    tension: 0.4,
                    pointRadius: 3,
                    pointHoverRadius: 6
                }
            ]
        }
        : null;


    const barConfig = {
        labels: Object.keys(keywordData || {}),

        datasets: [
            {
                label: "Mentions",
                data: Object.values(keywordData || {}),
                backgroundColor: "#3B82F6",
                borderRadius: 4,
                hoverBackgroundColor: "#2563EB"
            }
        ]
    };


    const radarConfig = {
        labels: Object.keys(pillarData || {}),

        datasets: [
            {
                label: "Business Health Score",
                data: Object.values(pillarData || {}),
                backgroundColor:
                    "rgba(46, 117, 182, 0.20)",
                borderColor: "#2E75B6",
                borderWidth: 2,
                pointBackgroundColor: "#1F4E79",
                pointBorderColor: "#FFFFFF",
                pointHoverBackgroundColor: "#FFFFFF",
                pointHoverBorderColor: "#1F4E79"
            }
        ]
    };


    const pageFeedback = feedbackPage?.content || [];

    const filteredFeedback = selectedKeyword
        ? pageFeedback.filter((feedback) =>
            feedback.keywords &&
            feedback.keywords.some(
                (keyword) =>
                    keyword.toLowerCase() ===
                    selectedKeyword.toLowerCase()
            )
        )
        : pageFeedback;


    return (
        <div className="min-h-screen bg-slate-50/50 p-6 font-sans text-slate-800">
            <div className="max-w-7xl mx-auto space-y-6">

                {/* Header */}
                <header className="flex flex-col lg:flex-row justify-between items-start lg:items-end gap-4 mb-8">

                    <div>
                        <h1 className="text-3xl font-extrabold tracking-tight text-slate-900">
                            Sentiment Intelligence
                        </h1>

                        <p className="text-slate-500 mt-1 font-medium">
                            Welcome, {localStorage.getItem("username")}
                        </p>
                    </div>

                    <div className="flex flex-col items-start lg:items-end gap-3">

                        <div className="flex flex-wrap items-center gap-2">
                            <span className="text-xs text-slate-500">
                                Last updated: {
                                    lastUpdated
                                        ? lastUpdated.toLocaleTimeString()
                                        : "Loading..."
                                }
                            </span>

                            <button
                                onClick={refreshNow}
                                className="flex items-center gap-2 bg-slate-700 text-white px-4 py-2 rounded-lg text-sm font-semibold hover:bg-slate-800"
                            >
                                <RefreshCw size={15} />
                                Refresh Now
                            </button>

                            <button
                                onClick={downloadCsv}
                                className="flex items-center gap-2 bg-emerald-600 text-white px-4 py-2 rounded-lg text-sm font-semibold hover:bg-emerald-700"
                            >
                                <Download size={15} />
                                Export CSV
                            </button>

                            <button
                                onClick={downloadPdf}
                                className="flex items-center gap-2 bg-red-600 text-white px-4 py-2 rounded-lg text-sm font-semibold hover:bg-red-700"
                            >
                                <Download size={15} />
                                Export PDF
                            </button>

                            <button
                                onClick={handleCleanSlate}
                                disabled={clearingData || loading}
                                className="flex items-center gap-2 bg-white border border-red-200 text-red-600 px-4 py-2 rounded-lg text-sm font-semibold hover:bg-red-50 disabled:opacity-50"
                            >
                                <Trash2 size={15} />
                                {clearingData ? "Clearing..." : "Clean Slate"}
                            </button>


                            <button
                                onClick={logout}
                                className="flex items-center gap-2 bg-slate-900 text-white px-4 py-2 rounded-lg text-sm font-semibold hover:bg-black"
                            >
                                <LogOut size={15} />
                                Logout
                            </button>
                        </div>

                        <div className="flex flex-wrap items-center gap-2">

                            <button
                                onClick={() => setQuickRange(7)}
                                className="bg-white border border-slate-200 text-slate-600 px-3 py-1.5 rounded-lg text-xs font-bold hover:bg-blue-50 hover:text-blue-600"
                            >
                                Last 7 Days
                            </button>

                            <button
                                onClick={() => setQuickRange(30)}
                                className="bg-white border border-slate-200 text-slate-600 px-3 py-1.5 rounded-lg text-xs font-bold hover:bg-blue-50 hover:text-blue-600"
                            >
                                Last 30 Days
                            </button>

                            <button
                                onClick={() => setQuickRange(90)}
                                className="bg-white border border-slate-200 text-slate-600 px-3 py-1.5 rounded-lg text-xs font-bold hover:bg-blue-50 hover:text-blue-600"
                            >
                                Last 90 Days
                            </button>

                            <div className="flex items-center gap-2 bg-white p-1.5 rounded-xl border border-slate-200 shadow-sm">
                                <Calendar
                                    size={18}
                                    className="text-blue-500 ml-2"
                                />

                                <input
                                    type="date"
                                    value={startDate}
                                    onChange={(event) => {
                                        setStartDate(
                                            event.target.value
                                        );
                                        setCurrentPage(0);
                                    }}
                                    className="text-sm text-slate-600 bg-transparent border-0 outline-none cursor-pointer"
                                />

                                <span className="text-slate-300">
                                    -
                                </span>

                                <input
                                    type="date"
                                    value={endDate}
                                    onChange={(event) => {
                                        setEndDate(
                                            event.target.value
                                        );
                                        setCurrentPage(0);
                                    }}
                                    className="text-sm text-slate-600 bg-transparent border-0 outline-none cursor-pointer"
                                />

                                {(startDate || endDate) && (
                                    <button
                                        onClick={clearDates}
                                        className="p-1.5 hover:bg-red-50 rounded-lg text-slate-400 hover:text-red-500"
                                    >
                                        <X size={16} />
                                    </button>
                                )}
                            </div>
                        </div>

                        <form
                            onSubmit={handleUpload}
                            className="flex flex-wrap items-center gap-2 bg-white p-1.5 rounded-xl border border-slate-200 shadow-sm"
                        >
                            <input
                                type="file"
                                accept=".csv,text/csv"
                                onChange={(event) =>
                                    setFile(
                                        event.target.files[0]
                                    )
                                }
                                onClick={(event) => {
                                    event.target.value = null;
                                }}
                                className="text-sm text-slate-500 file:mr-2 file:py-1.5 file:px-4 file:rounded-lg file:border-0 file:text-xs file:font-bold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100 cursor-pointer w-60"
                            />

                            <button
                                disabled={loading}
                                type="submit"
                                className="flex items-center gap-2 bg-blue-600 text-white px-5 py-2 rounded-lg text-sm font-semibold hover:bg-blue-700 disabled:opacity-50"
                            >
                                <UploadCloud size={16} />

                                {loading
                                    ? "Processing..."
                                    : "Analyze CSV"}
                            </button>
                        </form>

                    </div>
                </header>

                {/* Alert Banner */}
                {activeAlert && (
                    <div className="bg-red-50 border border-red-200 text-red-800 rounded-xl p-4 flex items-start gap-3">
                        <AlertCircle
                            size={22}
                            className="mt-0.5 text-red-600"
                        />

                        <div>
                            <p className="font-bold">
                                Negative Sentiment Alert
                            </p>

                            <p className="text-sm mt-1">
                                {activeAlert.message}
                            </p>
                        </div>
                    </div>
                )}

                {/* General Error */}
                {dashboardError && (
                    <div className="bg-red-50 border border-red-200 text-red-700 rounded-xl p-4 flex items-center gap-3">
                        <AlertCircle size={20} />
                        <span>{dashboardError}</span>
                    </div>
                )}

                {/* KPI cards */}
                <div className="grid grid-cols-1 md:grid-cols-4 gap-5">

                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow flex items-center justify-between">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">
                                Total Processed
                            </p>

                            <h3 className="text-3xl font-extrabold mt-1 text-slate-800">
                                {stats.total}
                            </h3>
                        </div>

                        <div className="bg-blue-50 p-4 rounded-xl text-blue-600">
                            <MessageSquare size={26} />
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow flex items-center justify-between">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">
                                Positive
                            </p>

                            <h3 className="text-3xl font-extrabold mt-1 text-emerald-600">
                                {stats.positive}
                            </h3>
                        </div>

                        <div className="bg-emerald-50 p-4 rounded-xl text-emerald-600">
                            <CheckCircle size={26} />
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow flex items-center justify-between">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">
                                Negative
                            </p>

                            <h3 className="text-3xl font-extrabold mt-1 text-red-600">
                                {stats.negative}
                            </h3>
                        </div>

                        <div className="bg-red-50 p-4 rounded-xl text-red-600">
                            <AlertCircle size={26} />
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow flex items-center justify-between">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">
                                Neutral
                            </p>

                            <h3 className="text-3xl font-extrabold mt-1 text-slate-600">
                                {stats.neutral}
                            </h3>
                        </div>

                        <div className="bg-slate-50 p-4 rounded-xl text-slate-600">
                            <MinusCircle size={26} />
                        </div>
                    </div>

                </div>

                {/* Trend and Keywords */}
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

                    <div className="lg:col-span-2 bg-white p-7 rounded-2xl border border-slate-100 shadow">
                        <div className="flex justify-between items-center mb-6">
                            <h3 className="text-lg font-bold flex items-center gap-2 text-slate-800">
                                <Activity
                                    size={20}
                                    className="text-blue-500"
                                />
                                Sentiment Trend Analysis
                            </h3>

                            <span className="text-xs font-bold text-blue-600 bg-blue-50 px-3 py-1.5 rounded-full border border-blue-100">
                                {startDate && endDate
                                    ? "Custom Date Range"
                                    : "All-Time History"}
                            </span>
                        </div>

                        <div className="h-[300px] w-full relative">
                            {stats.total > 0 && lineConfig ? (
                                <Line
                                    data={lineConfig}
                                    options={{
                                        responsive: true,
                                        maintainAspectRatio: false,
                                        interaction: {
                                            mode: "index",
                                            intersect: false
                                        }
                                    }}
                                />
                            ) : (
                                <div className="absolute inset-0 flex flex-col items-center justify-center text-slate-400 bg-slate-50 rounded-xl border border-dashed border-slate-200">
                                    <Inbox
                                        size={40}
                                        className="mb-3 opacity-50"
                                    />

                                    <p className="font-medium text-sm">
                                        No trend data available.
                                    </p>
                                </div>
                            )}
                        </div>
                    </div>

                    <div className="bg-white p-7 rounded-2xl border border-slate-100 shadow flex flex-col">
                        <h3 className="text-lg font-bold mb-1 flex items-center gap-2 text-slate-800">
                            <Hash
                                size={20}
                                className="text-blue-500"
                            />
                            Top 10 Keywords
                        </h3>

                        <p className="text-xs text-slate-400 mb-6 font-medium">
                            Click a keyword to filter the table.
                        </p>

                        <div className="flex-grow h-[260px] w-full relative">
                            {Object.keys(keywordData || {}).length > 0 ? (
                                <Bar
                                    data={barConfig}
                                    options={{
                                        indexAxis: "y",
                                        responsive: true,
                                        maintainAspectRatio: false,

                                        plugins: {
                                            legend: {
                                                display: false
                                            }
                                        },

                                        onClick: (
                                            event,
                                            elements
                                        ) => {
                                            if (
                                                elements.length > 0
                                            ) {
                                                const selectedIndex =
                                                    elements[0].index;

                                                setSelectedKeyword(
                                                    Object.keys(
                                                        keywordData
                                                    )[selectedIndex]
                                                );
                                            }
                                        }
                                    }}
                                />
                            ) : (
                                <div className="absolute inset-0 flex flex-col items-center justify-center text-slate-400 bg-slate-50 rounded-xl border border-dashed border-slate-200">
                                    <Inbox
                                        size={32}
                                        className="mb-2 opacity-50"
                                    />

                                    <p className="font-medium text-sm text-center px-4">
                                        Upload a CSV to extract keywords.
                                    </p>
                                </div>
                            )}
                        </div>
                    </div>

                </div>

                {/* Business Pillar Radar Chart */}
                <div className="bg-white p-7 rounded-2xl border border-slate-100 shadow">
                    <div className="flex justify-between items-center mb-6">
                        <div>
                            <h3 className="text-lg font-bold text-slate-800">
                                Business Pillar Health
                            </h3>

                            <p className="text-xs text-slate-400 mt-1">
                                Health score based on sentiment by business area.
                            </p>
                        </div>

                        <span className="text-xs font-bold text-blue-600 bg-blue-50 px-3 py-1.5 rounded-full border border-blue-100">
                            Score: 0â€“100
                        </span>
                    </div>

                    <div className="h-[360px] w-full relative">
                        {Object.keys(pillarData || {}).length > 0 ? (
                            <Radar
                                data={radarConfig}
                                options={{
                                    responsive: true,
                                    maintainAspectRatio: false,

                                    plugins: {
                                        legend: {
                                            position: "top"
                                        }
                                    },

                                    scales: {
                                        r: {
                                            min: 0,
                                            max: 100,

                                            ticks: {
                                                stepSize: 20
                                            }
                                        }
                                    }
                                }}
                            />
                        ) : (
                            <div className="absolute inset-0 flex flex-col items-center justify-center text-slate-400 bg-slate-50 rounded-xl border border-dashed border-slate-200">
                                <Inbox
                                    size={40}
                                    className="mb-3 opacity-50"
                                />

                                <p className="font-medium text-sm">
                                    Business health will appear after feedback analysis.
                                </p>
                            </div>
                        )}
                    </div>
                </div>

                {/* Feedback table */}
                <div className="bg-white rounded-2xl border border-slate-100 shadow overflow-hidden">

                    <div className="p-6 border-b border-slate-100 flex flex-col lg:flex-row justify-between lg:items-center gap-4">
                        <div>
                            <h3 className="text-lg font-bold text-slate-800">
                                Feedback Analysis Table
                            </h3>

                            <p className="text-xs text-slate-400 mt-1">
                                Search, filter, sort, and browse feedback records.
                            </p>
                        </div>

                        <div className="flex flex-wrap items-center gap-2">

                            <div className="flex items-center gap-2 bg-slate-50 px-4 py-2 rounded-xl border border-slate-200">
                                <Search
                                    size={16}
                                    className="text-slate-400"
                                />

                                <input
                                    type="text"
                                    placeholder="Search feedback..."
                                    value={searchText}
                                    onChange={(event) => {
                                        setSearchText(
                                            event.target.value
                                        );

                                        setCurrentPage(0);
                                    }}
                                    className="bg-transparent border-0 outline-none text-sm text-slate-600 w-48"
                                />
                            </div>

                            <select
                                value={sentimentFilter}
                                onChange={(event) => {
                                    setSentimentFilter(
                                        event.target.value
                                    );

                                    setCurrentPage(0);
                                }}
                                className="bg-white border border-slate-200 rounded-lg px-3 py-2 text-sm text-slate-600 outline-none"
                            >
                                <option value="">
                                    All Sentiments
                                </option>

                                <option value="Positive">
                                    Positive
                                </option>

                                <option value="Negative">
                                    Negative
                                </option>

                                <option value="Neutral">
                                    Neutral
                                </option>
                            </select>

                            <select
                                value={sortBy}
                                onChange={(event) => {
                                    setSortBy(event.target.value);
                                    setCurrentPage(0);
                                }}
                                className="bg-white border border-slate-200 rounded-lg px-3 py-2 text-sm text-slate-600 outline-none"
                            >
                                <option value="createdAt">
                                    Sort by Date
                                </option>

                                <option value="sentiment">
                                    Sort by Sentiment
                                </option>

                                <option value="confidenceScore">
                                    Sort by Confidence
                                </option>
                            </select>

                            <button
                                onClick={() => {
                                    setSortDirection(
                                        sortDirection === "asc"
                                            ? "desc"
                                            : "asc"
                                    );

                                    setCurrentPage(0);
                                }}
                                className="bg-slate-100 text-slate-700 px-3 py-2 rounded-lg text-sm font-semibold hover:bg-slate-200"
                            >
                                {sortDirection === "asc"
                                    ? "Ascending"
                                    : "Descending"}
                            </button>

                            {selectedKeyword && (
                                <button
                                    onClick={() =>
                                        setSelectedKeyword(null)
                                    }
                                    className="flex items-center gap-1.5 bg-blue-50 text-blue-700 px-3 py-2 rounded-lg text-xs font-bold hover:bg-blue-100"
                                >
                                    Keyword: "{selectedKeyword}"
                                    <X size={14} />
                                </button>
                            )}
                        </div>
                    </div>

                    <div className="overflow-x-auto">
                        <table className="w-full text-sm text-left">
                            <thead className="bg-slate-50 text-slate-500 font-semibold border-b border-slate-100 uppercase tracking-wider text-[11px]">
                                <tr>
                                    <th className="px-6 py-4">
                                        ID
                                    </th>

                                    <th className="px-6 py-4">
                                        Feedback Text
                                    </th>

                                    <th className="px-6 py-4">
                                        Sentiment
                                    </th>

                                    <th className="px-6 py-4">
                                        Confidence
                                    </th>

                                    <th className="px-6 py-4">
                                        Date
                                    </th>

                                    <th className="px-6 py-4">
                                        Keywords
                                    </th>
                                </tr>
                            </thead>

                            <tbody className="divide-y divide-slate-100">
                                {filteredFeedback.length === 0 ? (
                                    <tr>
                                        <td
                                            colSpan="6"
                                            className="px-6 py-20 text-center text-slate-400"
                                        >
                                            <Inbox
                                                size={40}
                                                className="mx-auto mb-3 opacity-40"
                                            />

                                            <span className="font-medium">
                                                No feedback records found.
                                            </span>
                                        </td>
                                    </tr>
                                ) : (
                                    filteredFeedback.map(
                                        (feedback) => (
                                            <tr
                                                key={feedback.id}
                                                className="hover:bg-blue-50/30 transition-colors"
                                            >
                                                <td className="px-6 py-5">
                                                    <span className="text-xs text-slate-500 font-mono">
                                                        {feedback.id
                                                            ? `${feedback.id.substring(0, 8)}...`
                                                            : "-"}
                                                    </span>
                                                </td>

                                                <td className="px-6 py-5 font-medium text-slate-700 max-w-[300px]">
                                                    {feedback.feedbackText}
                                                </td>

                                                <td className="px-6 py-5">
                                                    <span
                                                        className={`px-3 py-1.5 rounded-md text-xs font-bold border ${
                                                            feedback.sentiment === "Positive"
                                                                ? "bg-emerald-50 text-emerald-700 border-emerald-100"
                                                                : feedback.sentiment === "Negative"
                                                                    ? "bg-red-50 text-red-700 border-red-100"
                                                                    : "bg-slate-50 text-slate-700 border-slate-200"
                                                        }`}
                                                    >
                                                        {feedback.sentiment}
                                                    </span>
                                                </td>

                                                <td className="px-6 py-5 whitespace-nowrap">
                                                    {feedback.confidenceScore !==
                                                    null
                                                        ? `${(
                                                            feedback.confidenceScore *
                                                            100
                                                        ).toFixed(1)}%`
                                                        : "-"}
                                                </td>

                                                <td className="px-6 py-5 whitespace-nowrap text-slate-500">
                                                    {feedback.date ||
                                                        (
                                                            feedback.createdAt
                                                                ? new Date(
                                                                    feedback.createdAt
                                                                ).toLocaleDateString()
                                                                : "-"
                                                        )}
                                                </td>

                                                <td className="px-6 py-5">
                                                    <div className="flex flex-wrap gap-1.5">
                                                        {feedback.keywords?.map(
                                                            (
                                                                keyword,
                                                                index
                                                            ) => (
                                                                <span
                                                                    key={index}
                                                                    className="px-2 py-1 rounded text-xs font-medium border bg-white text-slate-600 border-slate-200"
                                                                >
                                                                    {keyword}
                                                                </span>
                                                            )
                                                        )}
                                                    </div>
                                                </td>
                                            </tr>
                                        )
                                    )
                                )}
                            </tbody>
                        </table>
                    </div>

                    {/* Pagination */}
                    <div className="flex flex-col sm:flex-row justify-between items-center gap-3 p-5 border-t border-slate-100 bg-slate-50/50">

                        <span className="text-sm text-slate-500">
                            Showing {feedbackPage?.numberOfElements || 0} of{" "}
                            {feedbackPage?.totalElements || 0} records
                        </span>

                        <div className="flex items-center gap-3">
                            <button
                                disabled={
                                    !feedbackPage ||
                                    feedbackPage.first
                                }
                                onClick={() =>
                                    setCurrentPage(
                                        Math.max(
                                            0,
                                            currentPage - 1
                                        )
                                    )
                                }
                                className="bg-white border border-slate-200 text-slate-700 px-4 py-2 rounded-lg text-sm font-semibold hover:bg-slate-100 disabled:opacity-40"
                            >
                                Previous
                            </button>

                            <span className="text-sm text-slate-600">
                                Page{" "}
                                {(feedbackPage?.number ?? 0) + 1}
                                {" "}of{" "}
                                {feedbackPage?.totalPages || 1}
                            </span>

                            <button
                                disabled={
                                    !feedbackPage ||
                                    feedbackPage.last
                                }
                                onClick={() =>
                                    setCurrentPage(
                                        currentPage + 1
                                    )
                                }
                                className="bg-white border border-slate-200 text-slate-700 px-4 py-2 rounded-lg text-sm font-semibold hover:bg-slate-100 disabled:opacity-40"
                            >
                                Next
                            </button>
                        </div>
                    </div>
                </div>

                <footer className="text-center text-slate-400 py-6">
                    Â© 2026 Real-Time Sentiment Analysis Dashboard
                </footer>

            </div>
        </div>
    );
}

export default ClientDashboard;


