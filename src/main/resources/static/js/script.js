const voterSelect = document.getElementById('voter-select');
const candidateSelect = document.getElementById('candidate-select');
const castVoteBtn = document.getElementById('cast-vote-btn');
const messageBox = document.getElementById('message-box');
const resultsContainer = document.getElementById('results-container');

const API_BASE_URL = '/api'; // Using relative path is better

/**
 * Fetches all candidates and voters from the backend and updates the UI.
 */
async function fetchData() {
    try {
        const [candidatesRes, votersRes] = await Promise.all([
            fetch(`${API_BASE_URL}/candidates`),
            fetch(`${API_BASE_URL}/voters`)
        ]);

        if (!candidatesRes.ok || !votersRes.ok) {
            throw new Error('Failed to fetch data from the server.');
        }

        const candidates = await candidatesRes.json();
        const voters = await votersRes.json();

        updateVoterDropdown(voters);
        updateCandidateDropdown(candidates);
        updateResults(candidates);

    } catch (error) {
        showMessage(error.message, 'error');
    }
}

/**
 * Populates the voter selection dropdown.
 */
function updateVoterDropdown(voters) {
    voterSelect.innerHTML = '<option value="">-- Please select a voter --</option>';
    voters.forEach(voter => {
        const option = document.createElement('option');
        option.value = voter.id;
        // Add a visual indicator if the voter has already voted
        option.textContent = `${voter.name} ${voter.hasVoted ? '(Already Voted)' : ''}`;
        option.disabled = voter.hasVoted;
        voterSelect.appendChild(option);
    });
}

/**
 * Populates the candidate selection dropdown.
 */
function updateCandidateDropdown(candidates) {
    candidateSelect.innerHTML = '<option value="">-- Please select a candidate --</option>';
    candidates.forEach(candidate => {
        const option = document.createElement('option');
        option.value = candidate.id;
        option.textContent = candidate.name;
        candidateSelect.appendChild(option);
    });
}

/**
 * Renders the current voting results.
 */
function updateResults(candidates) {
    resultsContainer.innerHTML = '';
    if (candidates.length === 0) {
        resultsContainer.innerHTML = '<p class="text-gray-500">No candidates found.</p>';
        return;
    }

    // Sort candidates by vote count in descending order
    const sortedCandidates = candidates.sort((a, b) => b.voteCount - a.voteCount);

    sortedCandidates.forEach(candidate => {
        const resultElement = document.createElement('div');
        resultElement.className = 'flex justify-between items-center bg-gray-50 p-3 rounded-lg';
        resultElement.innerHTML = `
            <span class="font-medium">${candidate.name}</span>
            <span class="font-bold text-lg text-indigo-600">${candidate.voteCount} Votes</span>
        `;
        resultsContainer.appendChild(resultElement);
    });
}

/**
 * Handles the vote casting logic.
 */
async function castVote() {
    const voterId = voterSelect.value;
    const candidateId = candidateSelect.value;

    if (!voterId || !candidateId) {
        showMessage('Please select both a voter and a candidate.', 'error');
        return;
    }

    castVoteBtn.disabled = true;
    castVoteBtn.textContent = 'Casting...';

    try {
        const response = await fetch(`${API_BASE_URL}/vote`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ voterId, candidateId }),
        });

        const resultText = await response.text();

        if (response.ok) {
            showMessage(resultText, 'success');
            // Refresh all data to show new results and updated voter status
            await fetchData();
        } else {
            showMessage(resultText, 'error');
        }
    } catch (error) {
        showMessage('An unexpected error occurred. Please try again.', 'error');
    } finally {
        castVoteBtn.disabled = false;
        castVoteBtn.textContent = 'Submit Vote';
    }
}

/**
 * Displays a message to the user.
 */
function showMessage(message, type) {
    messageBox.textContent = message;
    messageBox.className = 'mt-5 text-center p-3 rounded-lg text-sm'; // Reset classes
    if (type === 'success') {
        messageBox.classList.add('bg-green-100', 'text-green-800');
    } else {
        messageBox.classList.add('bg-red-100', 'text-red-800');
    }
}

// Event Listeners
document.addEventListener('DOMContentLoaded', fetchData);
castVoteBtn.addEventListener('click', castVote);
