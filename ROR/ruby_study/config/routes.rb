RubyStudy::Application.routes.draw do
  get "store/index"

  resources :products


   match ':controller(/:action(/:id))(.:format)'
   # get "blog/login" => "blog#login"
   # get "blog/index" => "blog#index"

end
