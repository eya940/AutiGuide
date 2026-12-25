import { useState, useEffect } from 'react';
import { AdminLayout } from '../../components/AdminLayout';
import {
  Search,
  Filter,
  Eye,
  User,
  Cake,
  TrendingUp,
  Loader2,
} from 'lucide-react';
import { motion } from 'framer-motion';
import { enfantService } from '../../api/enfantService';
import apiClient from '../../api/apiClient';

interface Child {
  id: number;
  name: string;
  age: number | null;
  birthdate: string | null;
  gender: string;
  parent: string;
  communicationLevel: number | null;
  socialScore: number | null;
  riskLevel: 'Faible' | 'Moyen' | 'Élevé' | 'Non évalué';
  testsCompleted: number | null;
}

// Calculer l'âge exact à partir de la date de naissance
const calculerAge = (dateNaissance: string | null): number | null => {
  if (!dateNaissance) return null;

  const birthDate = new Date(`${dateNaissance}T00:00:00`);

  if (isNaN(birthDate.getTime())) return null;

  const today = new Date();

  let age = today.getFullYear() - birthDate.getFullYear();

  const anniversaireNonPasse =
    today.getMonth() < birthDate.getMonth() ||
    (today.getMonth() === birthDate.getMonth() &&
      today.getDate() < birthDate.getDate());

  if (anniversaireNonPasse) {
    age--;
  }

  return age;
};

// Normaliser le niveau de risque retourné par le backend
const normaliserRisque = (
  niveau: string
): Child['riskLevel'] => {
  const valeur = (niveau || '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toUpperCase();

  switch (valeur) {
    case 'FAIBLE':
      return 'Faible';

    case 'MOYEN':
      return 'Moyen';

    case 'ELEVE':
      return 'Élevé';

    default:
      return 'Non évalué';
  }
};

export default function ChildrenManagementPage() {
  const [children, setChildren] = useState<Child[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterRisk, setFilterRisk] = useState<string>('Tous');

  useEffect(() => {
    fetchChildren();
  }, []);

  const fetchChildren = async () => {
    setLoading(true);

    try {
      // 1. Charger tous les enfants
      const data = await enfantService.getAllEnfants();

      if (!Array.isArray(data)) {
        setChildren([]);
        return;
      }

      // 2. Charger tous les parents
      const parentsRes = await apiClient.get('/parents');

      const parents = Array.isArray(parentsRes.data)
        ? parentsRes.data
        : [];

      // 3. Construire le mapping enfant → parent
      const parentMap: Record<number, string> = {};

      const parentsPromises = parents.map(async (parent: any) => {
        try {
          const enfantsRes = await apiClient.get(
            `/enfants/parent/${parent.id}`
          );

          if (Array.isArray(enfantsRes.data)) {
            enfantsRes.data.forEach((e: any) => {
              parentMap[e.id] =
                `${parent.prenom || ''} ${parent.nom || ''}`.trim();
            });
          }
        } catch (error) {
          console.error(
            `Erreur chargement enfants du parent ${parent.id}:`,
            error
          );
        }
      });

      await Promise.all(parentsPromises);

      // 4. Charger les résultats de chaque enfant
      const mapped = await Promise.all(
        data.map(async (e: any): Promise<Child> => {
          // Calcul de l'âge
          const age = calculerAge(e.dateNaissance);

          // Valeurs initiales : enfant non évalué
          let riskLevel: Child['riskLevel'] = 'Non évalué';

          let testsCompleted: number | null = null;

          // Pas de scores inventés
          let communicationLevel: number | null = null;
          let socialScore: number | null = null;

          try {
            const detailsRes = await apiClient.get(
              `/resultat/enfant/${e.id}/details`
            );

            if (Array.isArray(detailsRes.data)) {
              testsCompleted = detailsRes.data.length;

              if (detailsRes.data.length > 0) {
                // Trier les résultats du plus récent au plus ancien
                const resultats = [...detailsRes.data].sort(
                  (a: any, b: any) => {
                    const dateDifference =
                      new Date(b.dateEvaluation).getTime() -
                      new Date(a.dateEvaluation).getTime();

                    return dateDifference !== 0
                      ? dateDifference
                      : Number(b.id) - Number(a.id);
                  }
                );

                // Prendre le dernier résultat détaillé
                const dernierResultat = resultats[0];

                // Récupérer le vrai niveau de risque
                riskLevel = normaliserRisque(
                  dernierResultat.niveauRisque
                );

                communicationLevel =
                  typeof dernierResultat.communicationLevel === 'number'
                    ? dernierResultat.communicationLevel
                    : null;

                socialScore =
                  typeof dernierResultat.socialScore === 'number'
                    ? dernierResultat.socialScore
                    : null;
              }
            }
          } catch (error) {
            console.error(
              `Erreur chargement résultats enfant ${e.id}:`,
              error
            );
          }

          return {
            id: e.id,
            name: e.prenom || 'Sans prénom',
            age,
            birthdate: e.dateNaissance || null,
            gender:
              e.sexe === 'M'
                ? 'Garçon'
                : e.sexe === 'F'
                ? 'Fille'
                : 'Non renseigné',
            parent: parentMap[e.id] || 'Non assigné',
            communicationLevel,
            socialScore,
            riskLevel,
            testsCompleted,
          };
        })
      );

      setChildren(mapped);
    } catch (error) {
      console.error('Error fetching children:', error);
      setChildren([]);
    } finally {
      setLoading(false);
    }
  };

  // Recherche et filtrage
  const filteredChildren = children.filter((child) => {
    const name = child.name.toLowerCase();
    const parent = child.parent.toLowerCase();
    const search = searchTerm.toLowerCase();

    const matchesSearch =
      name.includes(search) || parent.includes(search);

    const matchesRisk =
      filterRisk === 'Tous' || child.riskLevel === filterRisk;

    return matchesSearch && matchesRisk;
  });

  // Couleur selon le niveau de risque
  const getRiskGradient = (risk: string) => {
    switch (risk) {
      case 'Faible':
        return 'from-emerald-500 to-teal-500';

      case 'Moyen':
        return 'from-orange-500 to-amber-500';

      case 'Élevé':
        return 'from-red-500 to-rose-500';

      default:
        return 'from-gray-500 to-gray-600';
    }
  };

  return (
    <AdminLayout>
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -20 }}
        animate={{ opacity: 1, y: 0 }}
        className="mb-8"
      >
        <h1 className="text-foreground mb-2 text-sky-600 inline-block">
          Gestion des Enfants
        </h1>

        <p className="text-muted-foreground">
          Suivre le développement et les résultats des enfants
        </p>
      </motion.div>

      {/* Search and Filter */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="bg-white/80 backdrop-blur-xl p-6 rounded-3xl shadow-xl border border-border/50 mb-8"
      >
        <div className="flex gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-4 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground" />

            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Rechercher un enfant..."
              className="w-full pl-12 pr-4 py-4 bg-white/50 border-2 border-border rounded-2xl focus:outline-none focus:border-rose-500 focus:bg-white transition-all"
            />
          </div>

          <div className="flex items-center gap-2">
            <Filter className="w-5 h-5 text-muted-foreground" />

            <select
              value={filterRisk}
              onChange={(e) => setFilterRisk(e.target.value)}
              className="px-6 py-4 bg-white/50 border-2 border-border rounded-2xl focus:outline-none focus:border-rose-500 focus:bg-white transition-all"
            >
              <option value="Tous">Tous</option>
              <option value="Faible">Faible</option>
              <option value="Moyen">Moyen</option>
              <option value="Élevé">Élevé</option>
              <option value="Non évalué">Non évalué</option>
            </select>
          </div>
        </div>
      </motion.div>

      {/* Children Grid */}
      {loading ? (
        <div className="flex items-center justify-center h-48">
          <Loader2 className="w-10 h-10 text-rose-400 animate-spin" />
        </div>
      ) : filteredChildren.length === 0 ? (
        <div className="bg-white/80 backdrop-blur-xl p-16 rounded-3xl shadow-xl border border-border/50 text-center">
          <User className="w-16 h-16 text-rose-200 mx-auto mb-4" />

          <p className="text-muted-foreground text-lg">
            Aucun enfant trouvé
          </p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {filteredChildren.map((child, index) => (
            <motion.div
              key={child.id}
              initial={{ opacity: 0, scale: 0.9 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: 0.2 + index * 0.1 }}
              className="group bg-white/80 backdrop-blur-xl p-6 rounded-3xl shadow-xl border border-border/50 hover:shadow-2xl hover:scale-[1.02] transition-all cursor-pointer"
            >
              {/* Enfant Header */}
              <div className="flex items-start justify-between mb-4">
                <div className="flex items-center gap-3">
                  <div className="w-16 h-16 bg-gradient-to-br from-blue-500 to-cyan-500 rounded-2xl flex items-center justify-center shadow-lg group-hover:scale-110 transition-transform">
                    <span className="text-white text-xl">
                      {child.name.charAt(0).toUpperCase()}
                    </span>
                  </div>

                  <div>
                    <h3 className="text-foreground">
                      {child.name}
                    </h3>

                    <p className="text-sm text-muted-foreground">
                      {child.age !== null
                        ? `${child.age} ans`
                        : 'Âge non disponible'}
                    </p>
                  </div>
                </div>

                <span
                  className={`px-4 py-1.5 rounded-full text-sm text-white bg-gradient-to-r ${getRiskGradient(child.riskLevel)} shadow-lg`}
                >
                  {child.riskLevel}
                </span>
              </div>

              {/* Parent and Birthdate */}
              <div className="space-y-3 mb-4">
                <div className="flex items-center gap-2 text-sm text-muted-foreground">
                  <User className="w-4 h-4" />

                  <span>Parent: {child.parent}</span>
                </div>

                <div className="flex items-center gap-2 text-sm text-muted-foreground">
                  <Cake className="w-4 h-4" />

                  <span>
                    {child.birthdate || 'Date non disponible'} • {child.gender}
                  </span>
                </div>
              </div>

              {/* Communication */}
              <div className="space-y-3 mb-4">
                <div>
                  <div className="flex justify-between text-sm mb-2">
                    <span className="text-muted-foreground">
                      Communication
                    </span>

                    <span className="text-foreground">
                      {child.communicationLevel !== null
                        ? `${child.communicationLevel}/10`
                        : 'Non disponible'}
                    </span>
                  </div>

                  <div className="h-2 bg-gradient-to-r from-blue-100 to-cyan-100 rounded-full overflow-hidden">
                    {child.communicationLevel !== null && (
                      <div
                        className="h-full bg-gradient-to-r from-blue-500 to-cyan-500 rounded-full transition-all"
                        style={{
                          width: `${child.communicationLevel * 10}%`,
                        }}
                      ></div>
                    )}
                  </div>
                </div>

                {/* Social */}
                <div>
                  <div className="flex justify-between text-sm mb-2">
                    <span className="text-muted-foreground">
                      Social
                    </span>

                    <span className="text-foreground">
                      {child.socialScore !== null
                        ? `${child.socialScore}/10`
                        : 'Non disponible'}
                    </span>
                  </div>

                  <div className="h-2 bg-gradient-to-r from-violet-100 to-purple-100 rounded-full overflow-hidden">
                    {child.socialScore !== null && (
                      <div
                        className="h-full bg-gradient-to-r from-violet-500 to-purple-600 rounded-full transition-all"
                        style={{
                          width: `${child.socialScore * 10}%`,
                        }}
                      ></div>
                    )}
                  </div>
                </div>
              </div>

              {/* Tests */}
              <div className="pt-4 border-t border-border flex items-center justify-between">
                <div className="flex items-center gap-2 text-sm text-muted-foreground">
                  <TrendingUp className="w-4 h-4" />

                  <span>
                    {child.testsCompleted !== null
                      ? `${child.testsCompleted} tests`
                      : 'Tests indisponibles'}
                  </span>
                </div>

                <button
                  type="button"
                  title="Voir les informations"
                  className="p-2 text-blue-600 hover:bg-blue-100 rounded-lg transition-all"
                >
                  <Eye className="w-4 h-4" />
                </button>
              </div>
            </motion.div>
          ))}
        </div>
      )}
    </AdminLayout>
  );
}