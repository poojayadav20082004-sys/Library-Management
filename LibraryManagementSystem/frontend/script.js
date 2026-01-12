const API_URL = "http://localhost:9090/books";

window.onload = loadBooks;

// ---------------- LOAD BOOKS ----------------
async function loadBooks() {
  const res = await fetch(API_URL);
  const books = await res.json();

  const table = document.getElementById("bookTable");
  const count = document.getElementById("bookCount");

  table.innerHTML = "";

  if (books.length === 0) {
    table.innerHTML = `
      <tr class="empty-row">
        <td colspan="8">
          <div class="empty-state">
            <div class="empty-icon">📚</div>
            <p>No books in your library yet</p>
            <p class="empty-subtext">Start by adding your first book above</p>
          </div>
        </td>
      </tr>
    `;
    count.innerText = "0 books";
    return;
  }

  count.innerText = `${books.length} books`;

  books.forEach(book => {
    const data = book.data || {};
    const row = document.createElement("tr");

    row.innerHTML = `
      <td>${data.title || ""}</td>
      <td>${data.author || ""}</td>
      <td>${data.category || ""}</td>
      <td>${data.isbn || ""}</td>
      <td>${data.copies ?? 0}</td>
      <td>${data.publisher || "-"}</td>
      <td>${data.year || "-"}</td>
      <td>
        <button class="btn-edit" onclick="editBook(${book.id})">✏️ Edit</button>
        <button class="btn-delete" onclick="deleteBook(${book.id})">🗑 Delete</button>
      </td>
    `;

    table.appendChild(row);
  });
}


// ---------------- ADD BOOK ----------------
async function addBook() {
  const book = {
    title: title.value,
    author: author.value,
    category: category.value,
    isbn: isbn.value,
    copies: Number(copies.value),
    publisher: publisher.value,
    year: Number(year.value)
  };

  // Basic validation
  if (!book.title || !book.author || !book.copies) {
    alert("Title, Author, and Copies are required");
    return;
  }

  await fetch(API_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(book)
  });

  clearForm();
  loadBooks();
}

// ---------------- DELETE BOOK ----------------
async function deleteBook(id) {
  if (!confirm("Are you sure you want to delete this book?")) return;

  await fetch(`${API_URL}/${id}`, {
    method: "DELETE"
  });

  loadBooks();
}

// ---------------- EDIT BOOK (FIXED) ----------------
async function editBook(id) {
  const res = await fetch(API_URL);
  const books = await res.json();

  const book = books.find(b => b.id === id);
  if (!book) {
    alert("Book not found");
    return;
  }

  const data = book.data;

  const title = prompt("Edit title:", data.title);
  if (title === null) return;

  const author = prompt("Edit author:", data.author);
  if (author === null) return;

  const category = prompt("Edit category:", data.category);
  if (category === null) return;

  const isbn = prompt("Edit ISBN:", data.isbn);
  if (isbn === null) return;

  const copies = prompt("Edit copies:", data.copies);
  if (copies === null) return;

  const publisher = prompt("Edit publisher:", data.publisher);
  if (publisher === null) return;

  const year = prompt("Edit year:", data.year);
  if (year === null) return;

  const updatedBook = {
    title,
    author,
    category,
    isbn,
    copies: Number(copies),
    publisher,
    year: Number(year)
  };

  await fetch(`${API_URL}/${id}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(updatedBook)
  });

  loadBooks();
}


// ---------------- CLEAR FORM ----------------
function clearForm() {
  title.value = "";
  author.value = "";
  category.value = "";
  isbn.value = "";
  copies.value = "";
  publisher.value = "";
  year.value = "";
}
