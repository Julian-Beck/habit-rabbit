/**
 * Optional performance measurement utility for the HabitRabbit frontend.
 *
 * <p>
 * This function dynamically imports the {@code web-vitals} library
 * and collects Core Web Vitals metrics if a callback function is provided.
 * </p>
 *
 * <p>
 * Measured metrics:
 * </p>
 * <ul>
 *   <li>{@code CLS} – Cumulative Layout Shift</li>
 *   <li>{@code FID} – First Input Delay</li>
 *   <li>{@code FCP} – First Contentful Paint</li>
 *   <li>{@code LCP} – Largest Contentful Paint</li>
 *   <li>{@code TTFB} – Time To First Byte</li>
 * </ul>
 *
 * <p>
 * The dynamic import ensures that performance measurement code
 * is only loaded when needed, keeping the initial bundle size smaller.
 * </p>
 *
 * @param {Function} onPerfEntry Callback function that receives
 * performance metric objects.
 */
const reportWebVitals = onPerfEntry => {
  if (onPerfEntry && onPerfEntry instanceof Function) {
    import('web-vitals').then(({ getCLS, getFID, getFCP, getLCP, getTTFB }) => {
      getCLS(onPerfEntry);
      getFID(onPerfEntry);
      getFCP(onPerfEntry);
      getLCP(onPerfEntry);
      getTTFB(onPerfEntry);
    });
  }
};

export default reportWebVitals;
