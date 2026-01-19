using OpenTabletDriver.Plugin;
using OpenTabletDriver.Plugin.Attributes;
using OpenTabletDriver.Plugin.Output;
using OpenTabletDriver.Plugin.Tablet;
using System;
using System.Numerics;
namespace SpeedAndPressFilter
{
    [PluginName("Speed and Press Filter")]
    public class SpeedAndPressFilter : IPositionedPipelineElement<IDeviceReport>
    {
        // Enable/disable formula-based filtering (speed/pressure calculation)
        [Property("Enable Formula Filtering")]
        [DefaultPropertyValue(true)]
        [ToolTip("Enable to use speed/pressure formula for filtering; disable for pressure-only threshold-based filtering using Force True Limit and Force Hold True Limit.")]
        public bool EnableFormulaFiltering { get; set; } = true;
        // Speed weight in the formula (higher values emphasize speed, lowering formula value)
        [Property("Formula - Speed Weight")]
        [DefaultPropertyValue(1.0f)]
        [ToolTip("Weight for speed in the formula (higher values emphasize speed more, reducing formula value).")]
        public float SpeedWeight
        {
            get => _speedWeight;
            set
            {
                _speedWeight = value;
                // Precompute inverse to avoid division in Consume
                inverseSpeedWeight = _speedWeight > 0 ? 1.0f / _speedWeight : 1.0f; // Avoid division by zero
            }
        }
        private float _speedWeight = 1.0f;
        // Pressure weight in the formula (higher values emphasize pressure, increasing formula value)
        [Property("Formula - Pressure Weight")]
        [DefaultPropertyValue(1.0f)]
        [ToolTip("Weight for pressure in the formula (higher values emphasize pressure more, increasing formula value).")]
        public float PressureWeight { get; set; } = 1.0f;
        // Threshold for starting pen-tip input based on formula value (used when formula filtering is enabled)
        [Property("Formula - Press Threshold")]
        [DefaultPropertyValue(500.0f)]
        [ToolTip("Threshold value to start allowing pen-tip input (formula must exceed this when formula filtering is enabled).")]
        public float PressThreshold { get; set; } = 500.0f;
        // Threshold for stopping pen-tip input based on formula value (used when formula filtering is enabled)
        [Property("Formula - Release Threshold")]
        [DefaultPropertyValue(300.0f)]
        [ToolTip("Threshold value to stop allowing pen-tip input (formula must drop below this when formula filtering is enabled).")]
        public float ReleaseThreshold { get; set; } = 300.0f;
        // Number of reports to measure speed over (1 uses previous, higher uses oldest of that many)
        [Property("Formula - Speed Window Size")]
        [DefaultPropertyValue(1)]
        [ToolTip("Number of reports to measure speed over (1 uses previous position, higher uses oldest of that many positions).")]
        public int SpeedWindowSize { get; set; } = 1;
        // Enable filtering of duplicate reports based on speed threshold
        [Property("Formula - Enable Duplicate Filter")]
        [DefaultPropertyValue(false)]
        [ToolTip("Enable to skip duplicate reports if last speed was above the threshold.")]
        public bool EnableDuplicateFilter { get; set; } = false;
        // Speed threshold above which duplicates are skipped
        [Property("Formula - Duplicate Speed Threshold")]
        [DefaultPropertyValue(1.0f)]
        [ToolTip("If last speed > this, and report is duplicate, skip it.")]
        public float DuplicateSpeedThreshold { get; set; } = 1.0f;
        // Enable filtering of reports too close in time
        [Property("Formula - Enable Close Report Filter")]
        [DefaultPropertyValue(false)]
        [ToolTip("Enable to ignore reports too close in time to the previous one.")]
        public bool EnableCloseReportFilter { get; set; } = false;
        // Time threshold (in milliseconds) below which reports are skipped
        [Property("Formula - Close Time Threshold")]
        [DefaultPropertyValue(2.0f)]
        [ToolTip("Ignore reports where time difference to previous < this in milliseconds.")]
        public float CloseTimeThreshold { get; set; } = 2.0f;
        // Pressure threshold to force isPressed to true, overriding formula
        [Property("Force True Limit")]
        [DefaultPropertyValue(1500.0f)]
        [ToolTip("Force isPressed to true if pressure exceeds this value, overriding formula check and enabling input when formula filtering is disabled.")]
        public float ForceTrueLimit { get; set; } = 1500.0f;
        // Pressure threshold to maintain isPressed when already true
        [Property("Force Hold True Limit")]
        [DefaultPropertyValue(1000.0f)]
        [ToolTip("Keep isPressed true if pressure stays above this value, enabling input until pressure drops below this when formula filtering is disabled.")]
        public float ForceHoldTrueLimit { get; set; } = 1000.0f;
        // Store previous position for SpeedWindowSize = 1
        private Vector2? previousPosition = null;
        // Store previous time for SpeedWindowSize = 1
        private DateTime previousTime = DateTime.MinValue;
        // Store position history for SpeedWindowSize > 1
        private LinkedList<(Vector2 Position, DateTime Time)> positionHistory = new LinkedList<(Vector2, DateTime)>();
        // Store last calculated speed
        private float lastSpeed = 0;
        // Store last valid formula value for state preservation
        private float lastValidFormulaValue = float.MaxValue;
        // Track whether pen-tip input is active
        private bool isPressed = false;
        // Counter for report processing
        private long calculationCount = 0;
        // Precomputed inverse of SpeedWeight for optimization
        private float inverseSpeedWeight = 1.0f;
        // Event to emit processed reports
        public event Action<IDeviceReport>? Emit;
        // Define pipeline position as post-transform
        public PipelinePosition Position => PipelinePosition.PostTransform;
        // Process incoming device reports
        public void Consume(IDeviceReport value)
        {
            // Check if the report is a tablet report
            if (value is ITabletReport report)
            {
                uint currentPressure = report.Pressure; // Capture pressure for pen-tip filtering
                DateTime currentTime = DateTime.Now; // Capture current time for all cases
                bool skipReport = false; // Flag to skip report processing
                // Apply filters and speed calculation only for tablet reports (pen-tip focus)
                if (EnableFormulaFiltering && (EnableDuplicateFilter || EnableCloseReportFilter))
                {
                    Vector2? lastPos;
                    DateTime lastTime;
                    if (SpeedWindowSize == 1)
                    {
                        lastPos = previousPosition;
                        lastTime = previousTime;
                    }
                    else
                    {
                        lastPos = positionHistory.Last?.Value.Position;
                        lastTime = positionHistory.Last?.Value.Time ?? DateTime.MinValue;
                    }
                    if (lastPos.HasValue)
                    {
                        float dx = report.Position.X - lastPos.Value.X;
                        float dy = report.Position.Y - lastPos.Value.Y;
                        double timeDelta = (currentTime - lastTime).TotalMilliseconds;
                        if (EnableDuplicateFilter && dx == 0 && dy == 0 && lastSpeed > DuplicateSpeedThreshold)
                        {
                            skipReport = true;
                        }
                        else if (EnableCloseReportFilter && timeDelta < CloseTimeThreshold)
                        {
                            skipReport = true;
                        }
                    }
                }
                // Calculate speed only if formula filtering is enabled and not skipped
                float speed = 0;
                if (EnableFormulaFiltering && !skipReport)
                {
                    Vector2 currentPosition = report.Position; // Update position only when needed
                    if (SpeedWindowSize == 1)
                    {
                        if (previousPosition.HasValue)
                        {
                            float dx = currentPosition.X - previousPosition.Value.X;
                            float dy = currentPosition.Y - previousPosition.Value.Y;
                            float distance = (float)Math.Sqrt(dx * dx + dy * dy);
                            double timeDelta = (currentTime - previousTime).TotalSeconds;
                            if (timeDelta > 0)
                            {
                                speed = (float)(distance / timeDelta);
                            }
                        }
                        previousPosition = currentPosition;
                        previousTime = currentTime;
                    }
                    else
                    {
                        positionHistory.AddLast((currentPosition, currentTime));
                        if (positionHistory.Count > SpeedWindowSize)
                        {
                            positionHistory.RemoveFirst();
                        }
                        if (positionHistory.Count >= 2)
                        {
                            var oldest = positionHistory.First?.Value;
                            if (oldest.HasValue)
                            {
                                float dx = currentPosition.X - oldest.Value.Position.X;
                                float dy = currentPosition.Y - oldest.Value.Position.Y;
                                float distance = (float)Math.Sqrt(dx * dx + dy * dy);
                                double timeDelta = (currentTime - oldest.Value.Time).TotalSeconds;
                                if (timeDelta > 0)
                                {
                                    speed = (float)(distance / timeDelta);
                                }
                            }
                        }
                    }
                }
                lastSpeed = skipReport ? lastSpeed : speed; // Update lastSpeed only if not skipped
                // Compute formula value only if formula filtering is enabled
                float formulaValue = float.MaxValue; // Default to max if not calculated
                if (EnableFormulaFiltering && !skipReport)
                {
                    if (speed < 0.001f)
                    {
                        formulaValue = float.MaxValue;
                    }
                    else
                    {
                        formulaValue = (PressureWeight * currentPressure) * inverseSpeedWeight / speed; // Use precomputed inverse
                    }
                    lastValidFormulaValue = formulaValue; // Update last valid only when calculated
                }
                calculationCount++; // Increment report counter
                // Apply pressure filtering for pen-tip input, ensuring filter applies with pen buttons
                bool anyButtonPressed = report.PenButtons != null && report.PenButtons.Any(b => b);
                if (currentPressure >= ForceTrueLimit)
                {
                    isPressed = true;
                }
                else if (isPressed && currentPressure >= ForceHoldTrueLimit)
                {
                    // Maintain isPressed if pressure is above hold limit
                }
                else if (currentPressure == 0)
                {
                    if (EnableFormulaFiltering && lastValidFormulaValue < ReleaseThreshold || !EnableFormulaFiltering)
                    {
                        isPressed = false;
                        if (!anyButtonPressed)
                        {
                            report.Pressure = 0;
                        }
                    }
                }
                else if (EnableFormulaFiltering)
                {
                    if (!isPressed)
                    {
                        if (!skipReport && formulaValue > PressThreshold)
                        {
                            isPressed = true;
                        }
                        else if (skipReport && lastValidFormulaValue > PressThreshold)
                        {
                            isPressed = true; // Preserve pressed state if last valid was above threshold
                        }
                        else if (!anyButtonPressed)
                        {
                            report.Pressure = 0;
                        }
                    }
                    else
                    {
                        if (!skipReport && formulaValue < ReleaseThreshold)
                        {
                            isPressed = false;
                            if (!anyButtonPressed)
                            {
                                report.Pressure = 0;
                            }
                        }
                        else if (skipReport && lastValidFormulaValue < ReleaseThreshold)
                        {
                            isPressed = false;
                            if (!anyButtonPressed)
                            {
                                report.Pressure = 0;
                            }
                        }
                    }
                }
                else if (!isPressed && currentPressure >= ForceTrueLimit)
                {
                    isPressed = true;
                }
                else if (isPressed && currentPressure < ForceHoldTrueLimit)
                {
                    isPressed = false;
                    if (!anyButtonPressed)
                    {
                        report.Pressure = 0;
                    }
                }
                else if (!anyButtonPressed)
                {
                    report.Pressure = 0; // Block input for all other cases when formula filtering is off
                }
                // Emit the processed report
                Emit?.Invoke(value);
            }
            else if (value is IAuxReport) // Pass through auxiliary reports unchanged
            {
                Emit?.Invoke(value); // Forward auxiliary button reports without modification
            }
        }
    }
}