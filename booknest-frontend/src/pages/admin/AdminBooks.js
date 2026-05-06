// AdminBooks.js - Admin: Add, Edit, Delete books
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { bookAPI } from '../../services/api';
import './AdminPages.css';

const emptyBook = { title:'', author:'', isbn:'', genre:'', publisher:'', price:'', stock:'', description:'', coverImageUrl:'', pages:'', language:'English', featured:false };

const AdminBooks = () => {
  const [books, setBooks]   = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing]   = useState(null); // null = add mode, object = edit mode
  const [form, setForm]         = useState(emptyBook);
  const [search, setSearch]     = useState('');
  const [saving, setSaving]     = useState(false);
  const [uploadingImage, setUploadingImage] = useState(false);

  useEffect(() => {
    fetchBooks();
  }, []);

  const fetchBooks = () => {
    setLoading(true);
    bookAPI.getAllBooks()
        .then(r => setBooks(r.data))
        .catch(() => toast.error('Failed to load books'))
        .finally(() => setLoading(false));
    // no return — correct for useEffect
  };
  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setForm(f => ({ ...f, [name]: type === 'checkbox' ? checked : value }));
  };

  const openAdd = () => { setForm(emptyBook); setEditing(null); setShowForm(true); };
  const openEdit = (book) => { setForm({ ...book, price: book.price||'', stock: book.stock||'' }); setEditing(book); setShowForm(true); };

  const handleImageUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploadingImage(true);
    try {
      const res = await bookAPI.uploadCover(file);
      setForm((current) => ({ ...current, coverImageUrl: res.data.imageUrl }));
      toast.success('Image uploaded to Cloudinary');
    } catch (err) {
      toast.error(err.response?.data?.error || 'Failed to upload image');
    } finally {
      setUploadingImage(false);
      e.target.value = '';
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault(); setSaving(true);
    try {
      const payload = { ...form, price: parseFloat(form.price), stock: parseInt(form.stock), pages: form.pages ? parseInt(form.pages) : null };
      if (editing) { await bookAPI.updateBook(editing.bookId, payload); toast.success('Book updated!'); }
      else          { await bookAPI.addBook(payload); toast.success('Book added!'); }
      setShowForm(false); fetchBooks();
    } catch (err) { toast.error(err.response?.data?.error || 'Failed to save'); }
    finally { setSaving(false); }
  };

  const deleteBook = async (bookId, title) => {
    if (!window.confirm(`Delete "${title}"?`)) return;
    try { await bookAPI.deleteBook(bookId); toast.success('Book deleted'); fetchBooks(); }
    catch { toast.error('Failed to delete'); }
  };

  const filtered = books.filter(b =>
    b.title?.toLowerCase().includes(search.toLowerCase()) ||
    b.author?.toLowerCase().includes(search.toLowerCase())
  );

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  return (
    <div className="admin-page container page-pad">
      <div className="flex-between" style={{marginBottom:24}}>
        <h1 className="page-title">📚 Manage Books</h1>
        <button className="btn btn-primary" onClick={openAdd}>+ Add New Book</button>
      </div>

      <input className="form-control" style={{maxWidth:400, marginBottom:20}}
        placeholder="Search books..." value={search} onChange={e=>setSearch(e.target.value)} />

      {/* Modal form */}
      {showForm && (
        <div style={{position:'fixed',inset:0,background:'rgba(0,0,0,0.5)',zIndex:999,display:'flex',alignItems:'center',justifyContent:'center',padding:20}}>
          <div className="card" style={{width:'100%',maxWidth:760,maxHeight:'90vh',overflow:'auto'}}>
            <div className="card-body">
              <div className="flex-between" style={{marginBottom:20}}>
                <h2>{editing ? 'Edit Book' : 'Add New Book'}</h2>
                <button style={{background:'none',border:'none',fontSize:'1.5rem',cursor:'pointer'}} onClick={()=>setShowForm(false)}>×</button>
              </div>
              <form onSubmit={handleSubmit}>
                <div className="admin-form-row">
                  {[{n:'title',l:'Title *',req:true},{n:'author',l:'Author *',req:true},{n:'isbn',l:'ISBN'},{n:'genre',l:'Genre *',req:true},{n:'publisher',l:'Publisher'},{n:'price',l:'Price (₹) *',t:'number',req:true},{n:'stock',l:'Stock *',t:'number',req:true},{n:'pages',l:'Pages',t:'number'},{n:'language',l:'Language'},{n:'coverImageUrl',l:'Cover Image URL'}].map(f=>(
                    <div key={f.n} className="form-group">
                      <label>{f.l}</label>
                      <input className="form-control" name={f.n} type={f.t||'text'} value={form[f.n]||''} onChange={handleChange} required={f.req} step={f.t==='number'?'0.01':undefined}/>
                    </div>
                  ))}
                </div>
                <div className="form-group">
                  <label>Upload Cover Image</label>
                  <div className="admin-upload-row">
                    <input type="file" accept="image/*" onChange={handleImageUpload} />
                    <span className="text-muted">{uploadingImage ? 'Uploading to Cloudinary...' : 'Choose a file to upload'}</span>
                  </div>
                  {form.coverImageUrl && (
                      <div className="admin-image-preview">
                        <img src={form.coverImageUrl} alt="Book cover preview" />
                        <div>
                          <p style={{fontWeight:700, marginBottom:6}}>Current Cover</p>
                          <a href={form.coverImageUrl} target="_blank" rel="noreferrer">{form.coverImageUrl}</a>
                        </div>
                      </div>
                  )}
                </div>
                <div className="form-group">
                  <label>Description</label>
                  <textarea className="form-control" name="description" rows={4} value={form.description||''} onChange={handleChange}/>
                </div>
                <label style={{display:'flex',alignItems:'center',gap:10,marginBottom:20,cursor:'pointer'}}>
                  <input type="checkbox" name="featured" checked={form.featured||false} onChange={handleChange}/>
                  <span>Mark as Featured (shown on homepage)</span>
                </label>
                <div style={{display:'flex',gap:12}}>
                  <button type="submit" className="btn btn-primary btn-lg" disabled={saving || uploadingImage}>{saving?'Saving...':editing?'Update Book':'Add Book'}</button>
                  <button type="button" className="btn btn-outline" onClick={()=>setShowForm(false)}>Cancel</button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}

      {/* Books table */}
      <div className="table-wrap">
        <table>
          <thead><tr><th>Cover</th><th>Title</th><th>Author</th><th>Genre</th><th>Price</th><th>Stock</th><th>Rating</th><th>Actions</th></tr></thead>
          <tbody>
            {filtered.map(book => (
              <tr key={book.bookId}>
                <td><img src={book.coverImageUrl||`https://via.placeholder.com/40x55/2c3e50/fff?text=B`} alt="" style={{width:36,height:50,objectFit:'cover',borderRadius:4}}/></td>
                <td style={{maxWidth:180}}><strong style={{display:'block',whiteSpace:'nowrap',overflow:'hidden',textOverflow:'ellipsis'}}>{book.title}</strong></td>
                <td>{book.author}</td>
                <td><span className="badge badge-primary">{book.genre}</span></td>
                <td>₹{book.price?.toFixed(2)}</td>
                <td><span className={`badge ${book.stock>5?'badge-success':book.stock>0?'badge-warning':'badge-danger'}`}>{book.stock}</span></td>
                <td>{'★'.repeat(Math.round(book.rating||0))} {book.rating?.toFixed(1)||'-'}</td>
                <td>
                  <div style={{display:'flex',gap:6}}>
                    <button className="btn btn-sm btn-outline" onClick={()=>openEdit(book)}>Edit</button>
                    <button className="btn btn-sm btn-danger" onClick={()=>deleteBook(book.bookId, book.title)}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
export default AdminBooks;
