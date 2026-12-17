const API_URL = '/api/books';

const elements = {
    tableBody: document.getElementById('books-table-body'),
    emptyState: document.getElementById('empty-state'),
    emptyMessage: document.getElementById('empty-message'),
    resultsCount: document.getElementById('results-count'),
    searchInput: document.getElementById('search-input'),
    searchField: document.getElementById('search-field'),
    sortField: document.getElementById('sort-field'),
    statusFilter: document.getElementById('status-filter'),
    totalStat: document.getElementById('stat-total'),
    readingStat: document.getElementById('stat-reading'),
    readStat: document.getElementById('stat-read'),
    dialog: document.getElementById('book-dialog'),
    form: document.getElementById('book-form'),
    dialogTitle: document.getElementById('dialog-title'),
    bookId: document.getElementById('book-id'),
    title: document.getElementById('book-title'),
    author: document.getElementById('book-author'),
    year: document.getElementById('book-year'),
    genre: document.getElementById('book-genre'),
    status: document.getElementById('book-status'),
    formError: document.getElementById('form-error'),
    saveButton: document.getElementById('save-button'),
    toast: document.getElementById('toast')
};

const STATUS = {
    UNREAD: 'Не прочитана',
    READING: 'Читаю',
    READ: 'Прочитана'
};

let allBooks = [];
let visibleBooks = [];
let searchTimer = null;
let toastTimer = null;

async function apiRequest(url, options = {}) {
    const requestOptions = {
        method: options.method || 'GET',
        headers: { Accept: 'application/json' }
    };

    if (options.body !== undefined) {
        requestOptions.headers['Content-Type'] = 'application/json';
        requestOptions.body = JSON.stringify(options.body);
    }

    const response = await fetch(url, requestOptions);
    const responseText = await response.text();
    let responseData = null;

    if (responseText) {
        try {
            responseData = JSON.parse(responseText);
        } catch {
            responseData = null;
        }
    }

    if (!response.ok) {
        const message = responseData?.error
            || responseData?.message
            || `Ошибка запроса: HTTP ${response.status}`;
        throw new Error(message);
    }

    return responseData;
}

function getStatusKey(status) {
    if (status === STATUS.UNREAD || status === 'UNREAD') return 'UNREAD';
    if (status === STATUS.READING || status === 'READING') return 'READING';
    if (status === STATUS.READ || status === 'READ') return 'READ';
    return 'UNKNOWN';
}

function getStatusClass(status) {
    switch (getStatusKey(status)) {
        case 'UNREAD': return 'status-unread';
        case 'READING': return 'status-reading';
        case 'READ': return 'status-read';
        default: return '';
    }
}

function getStatusLabel(status) {
    const key = getStatusKey(status);
    return STATUS[key] || String(status || 'Не указан');
}

function updateStatistics(books) {
    elements.totalStat.textContent = books.length;
    elements.readingStat.textContent = books.filter(
        book => getStatusKey(book.readingStatus) === 'READING'
    ).length;
    elements.readStat.textContent = books.filter(
        book => getStatusKey(book.readingStatus) === 'READ'
    ).length;
}

function compareBooks(first, second, field) {
    if (field === 'YEAR') {
        return Number(first.publicationYear) - Number(second.publicationYear);
    }

    const property = field === 'AUTHOR' ? 'author' : 'title';
    return String(first[property] || '').localeCompare(
        String(second[property] || ''),
        'ru',
        { sensitivity: 'base' }
    );
}

async function loadBooks() {
    setTableMessage('Загружаем вашу библиотеку…');

    try {
        const query = elements.searchInput.value.trim();
        const searchField = elements.searchField.value;
        const sortField = elements.sortField.value;

        allBooks = await apiRequest(API_URL) || [];
        updateStatistics(allBooks);

        let result;
        if (query) {
            const params = new URLSearchParams({ field: searchField, query });
            result = await apiRequest(`${API_URL}/search?${params.toString()}`) || [];
        } else if (sortField !== 'NONE') {
            const params = new URLSearchParams({ field: sortField });
            result = await apiRequest(`${API_URL}/sort?${params.toString()}`) || [];
        } else {
            result = allBooks;
        }

        if (query && sortField !== 'NONE') {
            result.sort((a, b) => compareBooks(a, b, sortField));
        }

        const statusFilter = elements.statusFilter.value;
        if (statusFilter !== 'ALL') {
            result = result.filter(book => getStatusLabel(book.readingStatus) === statusFilter);
        }

        visibleBooks = result;
        renderBooks(visibleBooks);
    } catch (error) {
        visibleBooks = [];
        elements.tableBody.replaceChildren();
        elements.emptyState.hidden = false;
        elements.emptyMessage.textContent = error.message;
        elements.resultsCount.textContent = 'Не удалось загрузить';
        showToast(error.message, true);
    }
}

function setTableMessage(message) {
    elements.emptyState.hidden = true;
    elements.tableBody.replaceChildren();
    const row = document.createElement('tr');
    const cell = document.createElement('td');
    cell.colSpan = 6;
    cell.className = 'table-message';
    cell.textContent = message;
    row.append(cell);
    elements.tableBody.append(row);
}

function createCell(text, className = '') {
    const cell = document.createElement('td');
    if (className) cell.className = className;
    cell.textContent = text ?? '';
    return cell;
}

function renderBooks(books) {
    elements.tableBody.replaceChildren();
    elements.resultsCount.textContent = `Показано ${books.length} из ${allBooks.length}`;

    if (books.length === 0) {
        elements.emptyState.hidden = false;
        elements.emptyMessage.textContent = allBooks.length === 0
            ? 'В библиотеке пока нет книг. Добавьте первую — и она появится здесь.'
            : 'По вашему запросу ничего не найдено. Попробуйте изменить поиск или фильтр.';
        return;
    }

    elements.emptyState.hidden = true;

    for (const book of books) {
        const row = document.createElement('tr');
        row.dataset.id = book.id;

        const bookCell = document.createElement('td');
        const bookInfo = document.createElement('div');
        bookInfo.className = 'book-cell';

        const cover = document.createElement('span');
        cover.className = 'book-mini-cover';
        cover.textContent = (book.title || 'К').trim().charAt(0).toUpperCase();
        cover.setAttribute('aria-hidden', 'true');

        const text = document.createElement('span');
        const title = document.createElement('span');
        title.className = 'book-title';
        title.textContent = book.title;
        const id = document.createElement('span');
        id.className = 'book-id';
        id.textContent = `ID ${book.id}`;
        text.append(title, id);
        bookInfo.append(cover, text);
        bookCell.append(bookInfo);
        row.append(bookCell);

        row.append(createCell(book.author));
        row.append(createCell(book.publicationYear, 'year-column'));
        row.append(createCell(book.genre));

        const statusCell = document.createElement('td');
        const status = document.createElement('span');
        status.className = `status-pill ${getStatusClass(book.readingStatus)}`;
        status.textContent = getStatusLabel(book.readingStatus);
        statusCell.append(status);
        row.append(statusCell);

        const actionsCell = document.createElement('td');
        const actions = document.createElement('div');
        actions.className = 'row-actions';

        const editButton = document.createElement('button');
        editButton.type = 'button';
        editButton.className = 'action-button';
        editButton.dataset.action = 'edit';
        editButton.textContent = 'Изменить';
        editButton.setAttribute('aria-label', `Изменить книгу ${book.title}`);

        const deleteButton = document.createElement('button');
        deleteButton.type = 'button';
        deleteButton.className = 'action-button delete';
        deleteButton.dataset.action = 'delete';
        deleteButton.textContent = 'Удалить';
        deleteButton.setAttribute('aria-label', `Удалить книгу ${book.title}`);

        actions.append(editButton, deleteButton);
        actionsCell.append(actions);
        row.append(actionsCell);
        elements.tableBody.append(row);
    }
}

function openAddDialog() {
    elements.form.reset();
    elements.bookId.value = '';
    elements.dialogTitle.textContent = 'Новая книга';
    elements.saveButton.textContent = 'Сохранить книгу';
    elements.year.max = String(new Date().getFullYear());
    elements.year.value = new Date().getFullYear();
    elements.status.value = STATUS.UNREAD;
    clearFormError();
    elements.dialog.showModal();
    elements.title.focus();
}

function openEditDialog(book) {
    elements.form.reset();
    elements.bookId.value = book.id;
    elements.dialogTitle.textContent = 'Редактировать книгу';
    elements.saveButton.textContent = 'Сохранить изменения';
    elements.year.max = String(new Date().getFullYear());
    elements.title.value = book.title || '';
    elements.author.value = book.author || '';
    elements.year.value = book.publicationYear;
    elements.genre.value = book.genre || '';
    elements.status.value = getStatusLabel(book.readingStatus);
    clearFormError();
    elements.dialog.showModal();
    elements.title.focus();
}

function clearFormError() {
    elements.formError.hidden = true;
    elements.formError.textContent = '';
}

function showFormError(message) {
    elements.formError.textContent = message;
    elements.formError.hidden = false;
}

async function saveBook(event) {
    event.preventDefault();
    clearFormError();

    const id = elements.bookId.value;
    const bookData = {
        title: elements.title.value.trim(),
        author: elements.author.value.trim(),
        publicationYear: Number(elements.year.value),
        genre: elements.genre.value.trim(),
        readingStatus: elements.status.value
    };

    elements.saveButton.disabled = true;
    elements.saveButton.textContent = 'Сохранение…';

    try {
        if (id) {
            await apiRequest(`${API_URL}/${id}`, { method: 'PUT', body: bookData });
            showToast('Изменения сохранены');
        } else {
            await apiRequest(API_URL, { method: 'POST', body: bookData });
            showToast('Книга добавлена в библиотеку');
        }

        elements.dialog.close();
        await loadBooks();
    } catch (error) {
        showFormError(error.message);
    } finally {
        elements.saveButton.disabled = false;
        elements.saveButton.textContent = id ? 'Сохранить изменения' : 'Сохранить книгу';
    }
}

async function deleteBook(book) {
    const confirmed = window.confirm(`Удалить книгу «${book.title}»?`);
    if (!confirmed) return;

    try {
        await apiRequest(`${API_URL}/${book.id}`, { method: 'DELETE' });
        showToast('Книга удалена');
        await loadBooks();
    } catch (error) {
        showToast(error.message, true);
    }
}

function showToast(message, isError = false) {
    clearTimeout(toastTimer);
    elements.toast.textContent = message;
    elements.toast.classList.toggle('error', isError);
    elements.toast.classList.add('visible');
    toastTimer = setTimeout(() => elements.toast.classList.remove('visible'), 3200);
}

function scheduleSearch() {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(loadBooks, 250);
}

document.getElementById('add-book-button').addEventListener('click', openAddDialog);
document.getElementById('empty-add-button').addEventListener('click', openAddDialog);
document.getElementById('refresh-button').addEventListener('click', loadBooks);
document.getElementById('cancel-button').addEventListener('click', () => elements.dialog.close());
document.getElementById('dialog-close-button').addEventListener('click', () => elements.dialog.close());
elements.form.addEventListener('submit', saveBook);
elements.searchInput.addEventListener('input', scheduleSearch);
elements.searchField.addEventListener('change', loadBooks);
elements.sortField.addEventListener('change', loadBooks);
elements.statusFilter.addEventListener('change', loadBooks);

elements.tableBody.addEventListener('click', event => {
    const button = event.target.closest('button[data-action]');
    if (!button) return;

    const row = button.closest('tr');
    const book = visibleBooks.find(item => String(item.id) === row?.dataset.id);
    if (!book) return;

    if (button.dataset.action === 'edit') openEditDialog(book);
    if (button.dataset.action === 'delete') deleteBook(book);
});

elements.dialog.addEventListener('click', event => {
    if (event.target === elements.dialog) elements.dialog.close();
});

loadBooks();
