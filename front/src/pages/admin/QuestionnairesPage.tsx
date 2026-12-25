import { useEffect, useState } from 'react';
import { AdminLayout } from '../../components/AdminLayout';
import apiClient from '../../api/apiClient';
import {
  Plus,
  Edit2,
  Trash2,
  X,
  Loader2,
  ClipboardList,
  ListChecks,
} from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';

interface Question {
  id?: number;
  contenu: string;
  ordre: number;
  categorie: string;
  reponseARisque: boolean;
}

interface Questionnaire {
  id: number;
  titre: string;
  ageMin: number;
  ageMax: number;
  dateCreation?: string;
}

const emptyQuestion = (): Question => ({
  contenu: '',
  ordre: 1,
  categorie: 'COMMUNICATION',
  reponseARisque: true,
});

export default function QuestionnairesPage() {
  const [questionnaires, setQuestionnaires] = useState<Questionnaire[]>([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [formData, setFormData] = useState({
    titre: '',
    ageMin: 0,
    ageMax: 12,
  });
  const [questions, setQuestions] = useState<Question[]>([]);

  const fetchQuestionnaires = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await apiClient.get('/questionnaire');
      setQuestionnaires(Array.isArray(res.data) ? res.data : []);
    } catch (err: any) {
      console.error('Erreur chargement questionnaires:', err);
      setError(
        err.response?.data?.message ||
        err.response?.data ||
        'Impossible de charger les questionnaires.'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchQuestionnaires();
  }, []);

  const openAdd = () => {
    setEditingId(null);
    setFormData({ titre: '', ageMin: 0, ageMax: 12 });
    setQuestions([emptyQuestion()]);
    setShowModal(true);
  };

  const openEdit = async (questionnaire: Questionnaire) => {
    setEditingId(questionnaire.id);
    setFormData({
      titre: questionnaire.titre,
      ageMin: questionnaire.ageMin,
      ageMax: questionnaire.ageMax,
    });

    try {
      const res = await apiClient.get(`/question/questionnaire/${questionnaire.id}`);
      setQuestions(
        Array.isArray(res.data) && res.data.length > 0
          ? res.data
              .sort((a: Question, b: Question) => a.ordre - b.ordre)
              .map((q: Question) => ({
                id: q.id,
                contenu: q.contenu,
                ordre: q.ordre,
                categorie: q.categorie || 'COMMUNICATION',
                reponseARisque: q.reponseARisque ?? true,
              }))
          : [emptyQuestion()]
      );
    } catch (err) {
      console.error('Erreur chargement questions:', err);
      setQuestions([emptyQuestion()]);
    }
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setEditingId(null);
  };

  const updateQuestion = (
    index: number,
    field: keyof Question,
    value: string | number | boolean
  ) => {
    setQuestions(current =>
      current.map((question, questionIndex) =>
        questionIndex === index
          ? { ...question, [field]: value }
          : question
      )
    );
  };

  return (
    <AdminLayout>
      <motion.div
        initial={{ opacity: 0, y: -20 }}
        animate={{ opacity: 1, y: 0 }}
        className="mb-8 flex items-center justify-between"
      >
        <div>
          <h1 className="text-foreground mb-2 text-sky-600 inline-block">
            Gestion des questionnaires
          </h1>
          <p className="text-muted-foreground">
            Créer, modifier et supprimer les questionnaires
          </p>
        </div>
        <button
          onClick={openAdd}
          className="flex items-center gap-2 bg-sky-600 text-white px-6 py-3 rounded-2xl shadow-lg"
        >
          <Plus className="w-5 h-5" />
          Ajouter
        </button>
      </motion.div>

      {error && (
        <div className="mb-6 p-4 bg-red-50 border border-red-200 text-red-700 rounded-2xl">
          {error}
        </div>
      )}

      {loading ? (
        <div className="flex items-center justify-center h-48">
          <Loader2 className="w-10 h-10 text-sky-500 animate-spin" />
        </div>
      ) : questionnaires.length === 0 ? (
        <div className="bg-white/80 p-16 rounded-3xl shadow-xl border text-center">
          <ClipboardList className="w-16 h-16 text-sky-200 mx-auto mb-4" />
          <p className="text-muted-foreground">Aucun questionnaire disponible</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {questionnaires.map((questionnaire, index) => (
            <motion.div
              key={questionnaire.id}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.08 }}
              className="bg-white/80 rounded-3xl shadow-xl border p-6"
            >
              <div className="flex items-start justify-between mb-5">
                <div className="w-14 h-14 rounded-2xl bg-gradient-to-br from-sky-500 to-cyan-500 flex items-center justify-center">
                  <ListChecks className="w-7 h-7 text-white" />
                </div>
                <span className="px-3 py-1.5 rounded-full bg-sky-100 text-sky-700 text-sm">
                  {questionnaire.ageMin}-{questionnaire.ageMax} ans
                </span>
              </div>
              <h3 className="text-foreground mb-5">{questionnaire.titre}</h3>
              <div className="flex gap-2">
                <button
                  onClick={() => openEdit(questionnaire)}
                  className="flex-1 p-2 text-blue-600 hover:bg-blue-100 rounded-lg"
                >
                  <Edit2 className="w-4 h-4 mx-auto" />
                </button>
                <button
                  onClick={async () => {
                    if (!window.confirm('Supprimer ce questionnaire ?')) return;
                    try {
                      await apiClient.delete(`/questionnaire/${questionnaire.id}`);
                      await fetchQuestionnaires();
                    } catch (err) {
                      console.error('Erreur suppression questionnaire:', err);
                      setError('Impossible de supprimer ce questionnaire.');
                    }
                  }}
                  className="flex-1 p-2 text-red-600 hover:bg-red-100 rounded-lg"
                >
                  <Trash2 className="w-4 h-4 mx-auto" />
                </button>
              </div>
            </motion.div>
          ))}
        </div>
      )}

      <AnimatePresence>
        {showModal && (
          <>
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={closeModal}
              className="fixed inset-0 bg-black/50 z-50"
            />
            <motion.div
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="fixed inset-0 z-50 flex items-center justify-center p-4 pointer-events-none"
            >
              <form
                onSubmit={async event => {
                  event.preventDefault();
                  if (!formData.titre.trim()) {
                    setError('Le titre du questionnaire est obligatoire.');
                    return;
                  }
                  if (formData.ageMin > formData.ageMax) {
                    setError('L’âge minimum doit être inférieur à l’âge maximum.');
                    return;
                  }
                  if (questions.some(q => !q.contenu.trim())) {
                    setError('Toutes les questions doivent avoir un texte.');
                    return;
                  }

                  setSaving(true);
                  setError('');
                  try {
                    let questionnaireId = editingId;
                    const payload = {
                      ...formData,
                      dateCreation:
                        questionnaires.find(q => q.id === editingId)?.dateCreation,
                    };

                    if (editingId) {
                      await apiClient.put(`/questionnaire/${editingId}`, payload);
                    } else {
                      const res = await apiClient.post('/questionnaire', payload);
                      questionnaireId = res.data.id;
                    }

                    if (questionnaireId) {
                      await apiClient.put(
                        `/question/questionnaire/${questionnaireId}/toutes`,
                        questions.map((question, index) => ({
                          id: editingId ? question.id : null,
                          contenu: question.contenu,
                          ordre: index + 1,
                          categorie: question.categorie,
                          reponseARisque: question.reponseARisque,
                        }))
                      );
                    }

                    closeModal();
                    await fetchQuestionnaires();
                  } catch (err: any) {
                    console.error('Erreur sauvegarde questionnaire:', err);
                    setError(
                      err.response?.data?.message ||
                      err.response?.data ||
                      'Impossible d’enregistrer le questionnaire.'
                    );
                  } finally {
                    setSaving(false);
                  }
                }}
                className="bg-white rounded-3xl p-8 w-full max-w-3xl max-h-[90vh] overflow-y-auto pointer-events-auto"
              >
                <div className="flex items-center justify-between mb-6">
                  <h2 className="text-xl text-sky-600 font-semibold">
                    {editingId ? 'Modifier le questionnaire' : 'Ajouter un questionnaire'}
                  </h2>
                  <button type="button" onClick={closeModal}>
                    <X className="w-5 h-5" />
                  </button>
                </div>

                {error && (
                  <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 rounded-xl text-sm">
                    {error}
                  </div>
                )}

                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
                  <div className="md:col-span-1">
                    <label className="block text-sm mb-2">Titre</label>
                    <input
                      value={formData.titre}
                      onChange={event =>
                        setFormData({ ...formData, titre: event.target.value })
                      }
                      className="w-full px-4 py-3 border-2 rounded-xl"
                    />
                  </div>
                  <div>
                    <label className="block text-sm mb-2">Âge minimum</label>
                    <input
                      type="number"
                      min="0"
                      max="12"
                      value={formData.ageMin}
                      onChange={event =>
                        setFormData({ ...formData, ageMin: Number(event.target.value) })
                      }
                      className="w-full px-4 py-3 border-2 rounded-xl"
                    />
                  </div>
                  <div>
                    <label className="block text-sm mb-2">Âge maximum</label>
                    <input
                      type="number"
                      min="0"
                      max="12"
                      value={formData.ageMax}
                      onChange={event =>
                        setFormData({ ...formData, ageMax: Number(event.target.value) })
                      }
                      className="w-full px-4 py-3 border-2 rounded-xl"
                    />
                  </div>
                </div>

                <div className="flex items-center justify-between mb-3">
                  <h3 className="font-medium">Questions</h3>
                  <button
                    type="button"
                    onClick={() =>
                      setQuestions(current => [
                        ...current,
                        { ...emptyQuestion(), ordre: current.length + 1 },
                      ])
                    }
                    className="text-sky-600 text-sm flex items-center gap-1"
                  >
                    <Plus className="w-4 h-4" />
                    Ajouter une question
                  </button>
                </div>

                <div className="space-y-4">
                  {questions.map((question, index) => (
                    <div key={question.id ?? index} className="border-2 rounded-2xl p-4">
                      <div className="flex gap-3 mb-3">
                        <span className="w-8 h-8 shrink-0 rounded-full bg-sky-100 text-sky-700 flex items-center justify-center text-sm">
                          {index + 1}
                        </span>
                        <input
                          value={question.contenu}
                          onChange={event =>
                            updateQuestion(index, 'contenu', event.target.value)
                          }
                          placeholder="Texte de la question"
                          className="flex-1 px-4 py-3 border-2 rounded-xl"
                        />
                      </div>
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                        <select
                          value={question.categorie}
                          onChange={event =>
                            updateQuestion(index, 'categorie', event.target.value)
                          }
                          className="px-4 py-3 border-2 rounded-xl"
                        >
                          <option value="COMMUNICATION">Communication</option>
                          <option value="SOCIAL">Social</option>
                          <option value="COMPORTEMENT">Comportement</option>
                          <option value="JEU">Jeu</option>
                        </select>
                        <select
                          value={question.reponseARisque ? 'oui' : 'non'}
                          onChange={event =>
                            updateQuestion(
                              index,
                              'reponseARisque',
                              event.target.value === 'oui'
                            )
                          }
                          className="px-4 py-3 border-2 rounded-xl"
                        >
                          <option value="oui">Oui est à risque</option>
                          <option value="non">Non est à risque</option>
                        </select>
                      </div>
                      {questions.length > 1 && (
                        <button
                          type="button"
                          onClick={() =>
                            setQuestions(current =>
                              current.filter((_, questionIndex) => questionIndex !== index)
                            )
                          }
                          className="mt-3 text-red-600 text-sm"
                        >
                          Supprimer cette question
                        </button>
                      )}
                    </div>
                  ))}
                </div>

                <div className="flex gap-3 mt-8">
                  <button
                    type="button"
                    onClick={closeModal}
                    className="flex-1 py-3 border-2 rounded-2xl"
                  >
                    Annuler
                  </button>
                  <button
                    type="submit"
                    disabled={saving}
                    className="flex-1 py-3 bg-sky-600 text-white rounded-2xl disabled:opacity-60"
                  >
                    {saving ? 'Enregistrement...' : 'Enregistrer'}
                  </button>
                </div>
              </form>
            </motion.div>
          </>
        )}
      </AnimatePresence>
    </AdminLayout>
  );
}
