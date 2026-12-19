"use client"

import { FormEvent, useEffect, useState } from "react"
import { apiRequest } from "@/lib/api"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"

type DocumentItem = { id: number; title: string; version: number; status: string; effective_date: string | null; scope_tags: string[]; uploaded_at: string }

export function DocumentLibrary() {
  const [documents, setDocuments] = useState<DocumentItem[]>([])
  const [title, setTitle] = useState(""); const [content, setContent] = useState(""); const [tags, setTags] = useState(""); const [effectiveDate, setEffectiveDate] = useState("")
  const [message, setMessage] = useState(""); const [busy, setBusy] = useState(false)
  const refresh = async () => setDocuments(await apiRequest<DocumentItem[]>("/api/documents/"))
  useEffect(() => { refresh().catch((error) => setMessage(error.message)) }, [])

  async function upload(event: FormEvent) {
    event.preventDefault(); setBusy(true); setMessage("")
    try {
      await apiRequest<DocumentItem>("/api/documents/", { method: "POST", body: JSON.stringify({ title, content, effective_date: effectiveDate ? new Date(`${effectiveDate}T00:00:00`).toISOString() : null, scope_tags: tags.split(",").map((tag) => tag.trim()).filter(Boolean), metadata: {} }) })
      setTitle(""); setContent(""); setTags(""); setEffectiveDate(""); setMessage("Document uploaded and indexed."); await refresh()
    } catch (error) { setMessage(error instanceof Error ? error.message : "Document upload failed.") }
    finally { setBusy(false) }
  }

  async function archive(document: DocumentItem) {
    if (!window.confirm(`Archive “${document.title}”?`)) return
    try { await apiRequest(`/api/documents/${document.id}`, { method: "DELETE" }); setMessage("Document archived."); await refresh() }
    catch (error) { setMessage(error instanceof Error ? error.message : "Could not archive document.") }
  }

  return <div className="space-y-6"><Card><CardHeader><CardTitle>Add a policy document</CardTitle><CardDescription>Uploaded text is split into passages and added to the verification search index.</CardDescription></CardHeader>
    <CardContent><form className="space-y-3" onSubmit={upload}><input required className="w-full rounded-md border p-2" placeholder="Document title" value={title} onChange={(e) => setTitle(e.target.value)} />
      <textarea required className="min-h-40 w-full rounded-md border p-2" placeholder="Paste document text" value={content} onChange={(e) => setContent(e.target.value)} />
      <div className="grid gap-3 md:grid-cols-2"><input type="date" className="rounded-md border p-2" value={effectiveDate} onChange={(e) => setEffectiveDate(e.target.value)} /><input className="rounded-md border p-2" placeholder="Scope tags, comma separated" value={tags} onChange={(e) => setTags(e.target.value)} /></div>
      <Button disabled={busy}>{busy ? "Uploading…" : "Upload and index"}</Button></form>{message && <p role="status" className="mt-3 text-sm">{message}</p>}</CardContent></Card>
    <Card><CardHeader><CardTitle>Documents</CardTitle></CardHeader><CardContent className="space-y-3">
      {!documents.length && <p className="text-sm text-gray-600">No documents found.</p>}
      {documents.map((doc) => <div key={doc.id} className="flex flex-wrap items-center justify-between gap-3 rounded-md border p-3"><div><strong>{doc.title}</strong><p className="text-sm text-gray-600">v{doc.version} · {doc.status} · {doc.effective_date ? new Date(doc.effective_date).toLocaleDateString() : "No effective date"}</p><p className="text-xs text-gray-500">{doc.scope_tags?.join(", ")}</p></div>{doc.status === "active" && <Button variant="outline" size="sm" onClick={() => archive(doc)}>Archive</Button>}</div>)}
    </CardContent></Card></div>
}
