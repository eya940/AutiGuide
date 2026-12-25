import { useLocation, useNavigate } from 'react-router-dom';
import { Layout } from '../components/Layout';
import {
  ArrowLeft,
  BookOpen,
  Video,
  FileText,
  ExternalLink,
} from 'lucide-react';

interface Resource {
  id: number;
  titre?: string;
  title?: string;
  contenu?: string;
  description?: string;
  categorie?: string;
  category?: string;
  type?: string;
  lien?: string;
}

export default function ResourceDetailsPage() {
  const navigate = useNavigate();
  const location = useLocation();

  const resource = (location.state as { resource?: Resource })?.resource;

  if (!resource) {
    return (
      <Layout>
        <div className="text-center py-20">
          <p className="text-muted-foreground mb-6">
            Ressource introuvable.
          </p>

          <button
            onClick={() => navigate('/resources')}
            className="bg-sky-600 text-white px-6 py-3 rounded-xl"
          >
            Retour aux ressources
          </button>
        </div>
      </Layout>
    );
  }

  const title = resource.titre || resource.title || 'Sans titre';

  const category =
    resource.categorie || resource.category || 'Autre';

  // Récupérer le contenu envoyé par le Backend
  const description =
    resource.contenu ||
    resource.description ||
    'Aucune description disponible.';

  const Icon =
    resource.type === 'video'
      ? Video
      : resource.type === 'guide'
      ? BookOpen
      : FileText;

  return (
    <Layout>
      <div className="max-w-4xl mx-auto">

        {/* Retour */}
        <button
          onClick={() => navigate('/resources')}
          className="flex items-center gap-2 text-sky-600 hover:gap-3 transition-all mb-8"
        >
          <ArrowLeft className="w-5 h-5" />
          Retour aux ressources
        </button>

        {/* Resource Details */}
        <div className="bg-white/80 backdrop-blur-xl rounded-3xl shadow-xl border border-border/50 overflow-hidden">

          <div className="h-2 bg-gradient-to-r from-sky-500 to-indigo-600" />

          <div className="p-8 md:p-12">

            {/* Icon et catégorie */}
            <div className="flex items-center gap-4 mb-6">
              <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-sky-500 to-indigo-600 flex items-center justify-center shadow-lg">
                <Icon className="w-8 h-8 text-white" />
              </div>

              <span className="px-4 py-2 rounded-full bg-sky-100 text-sky-700 text-sm">
                {category}
              </span>
            </div>

            {/* Titre */}
            <h1 className="text-2xl md:text-3xl font-bold text-foreground mb-6">
              {title}
            </h1>

            {/* Description / Contenu */}
            <div className="border-t border-border pt-6">
              <h2 className="font-semibold text-lg mb-3">
                Description
              </h2>

              <p className="text-muted-foreground leading-relaxed whitespace-pre-line">
                {description}
              </p>
            </div>

            {/* Lien externe */}
            {resource.lien && (
              <a
                href={resource.lien}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-2 mt-8 bg-sky-600 hover:bg-sky-700 text-white px-6 py-3 rounded-xl transition-all"
              >
                Consulter la ressource
                <ExternalLink className="w-4 h-4" />
              </a>
            )}

          </div>
        </div>
      </div>
    </Layout>
  );
}