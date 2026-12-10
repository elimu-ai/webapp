<content:title>
    🎓 Student #${student.id} - LETTER_IDENTIFICATION
</content:title>

<content:section cssId="studentLetterIdentificationPage">
    <p>
        <a href="<spring:url value='/analytics/students/${student.id}' />">&larr; Student #${student.id}</a>
    </p>

    <h5>Letter-sound mastery over time (${letterSoundCount})</h5>
    <div class="card-panel">
        <p class="grey-text">
            Each line is the estimated probability of recalling one letter-sound. The estimate starts at 0% and moves
            30% of the way towards each new assessment score. It does not account for forgetting over time.
        </p>
        <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.4/dist/chart.umd.min.js"></script>
        <canvas id="letterSoundMasteryChart"></canvas>
        <script>
            const chartData = ${chartDataJson};
            const formatPercentage = (value) => Math.round(value * 100) + '%';

            // One line per letter-sound, with a dot at its latest value
            const datasets = chartData.datasets.map((dataset, index) => {
                const color = 'hsl(' + (index * 137.5) % 360 + ', 60%, 45%)';
                return {
                    ...dataset,
                    backgroundColor: color,
                    borderColor: color,
                    borderWidth: 2,
                    pointRadius: (context) => context.dataIndex === chartData.labels.length - 1 ? 5 : 0
                };
            });
            datasets.push({
                label: 'Mastery threshold (80%)',
                data: Array(chartData.labels.length).fill(0.8),
                backgroundColor: 'rgba(97,97,97, 0.7)', // #616161 grey darken-2
                borderColor: 'rgba(97,97,97, 0.7)', // #616161 grey darken-2
                borderWidth: 4,
                pointRadius: 0
            });

            new Chart(document.getElementById('letterSoundMasteryChart'), {
                type: 'line',
                data: {
                    labels: chartData.labels,
                    datasets: datasets
                },
                options: {
                    interaction: {
                        mode: 'nearest',
                        intersect: false
                    },
                    plugins: {
                        tooltip: {
                            callbacks: {
                                label: (context) => context.dataset.label + ': ' + formatPercentage(context.parsed.y)
                            }
                        }
                    },
                    scales: {
                        x: {
                            title: { display: true, text: 'Date' }
                        },
                        y: {
                            title: { display: true, text: 'Mastery' },
                            min: 0,
                            max: 1,
                            ticks: { callback: formatPercentage }
                        }
                    }
                }
            });
        </script>
    </div>
</content:section>
