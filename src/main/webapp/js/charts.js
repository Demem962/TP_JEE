// Graphique camembert – Répartition par catégorie
if (document.getElementById('chartCategorie') && dataCat.labels.length > 0) {
    new Chart(document.getElementById('chartCategorie'), {
        type: 'doughnut',
        data: {
            labels: dataCat.labels,
            datasets: [{
                data: dataCat.values,
                backgroundColor: [
                    '#6366f1','#f59e0b','#10b981','#ef4444','#3b82f6','#ec4899','#8b5cf6','#14b8a6'
                ]
            }]
        },
        options: { plugins: { legend: { position: 'right' } } }
    });
}

// Graphique courbe – Évolution mensuelle
if (document.getElementById('chartEvolution') && dataEvo.labels.length > 0) {
    new Chart(document.getElementById('chartEvolution'), {
        type: 'line',
        data: {
            labels: dataEvo.labels,
            datasets: [{
                label: 'Dépenses',
                data: dataEvo.values,
                borderColor: '#6366f1',
                backgroundColor: 'rgba(99,102,241,.1)',
                fill: true,
                tension: .3
            }]
        },
        options: {
            scales: { y: { beginAtZero: true } },
            plugins: { legend: { display: false } }
        }
    });
}
